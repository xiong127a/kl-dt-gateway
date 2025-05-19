package com.zb.kl.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.StatusConst;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.util.IgniteCacheUtil;
import com.zb.kl.util.OkHttpCli;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 孪生体服务轮询调用策略-只用twinId，不用能力中心和线程code
 */
@Slf4j
@Service
public class TwinServiceByTwinCodeRoundRobinService implements LoadService{

    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    //请求计数,同一个孪生体服务可能在多个节点，通过它统计请求次数轮询
    private static final Map<String, AtomicInteger> roundRobinIndexes = new ConcurrentHashMap<>();
    private static Integer pos = 0;

    /**
     * 使用zk动态获取engine服务器IP
     * @param requestParamDto
     * @return
     */
    @Override
    public String getServerIP(RequestParamDto requestParamDto) {
        Set<String> engineIpSet = zkServiceDiscovery.getEngineIpSet();
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            String twinCode = requestParamDto.getTwinCode();
            /**
             * Hash 结构
             * 	key:digital:twin:[twinCode]
             * 	hashKey:[ip]
             * 	hashValue:[status]
             */
            //是否需要重新创建孪生体服务标志
            Boolean transferServiceflag = false;
            Map<String, String> ipHashList = IgniteCacheUtil.getHashEntries(Const.DIGITAL_TWIN + twinCode);
            //已经初始化过孪生体时
            if (CollUtil.isNotEmpty(ipHashList)){
                List<Object> ipList = ipHashList.keySet().stream().collect(Collectors.toList());
                String key = twinCode;
                AtomicInteger index = roundRobinIndexes.computeIfAbsent(key, k -> new AtomicInteger(0));
                // 使用轮询索引获取IP地址
                int currentIndex = index.getAndIncrement();
                // 如果索引超出范围，则重置为0
                if (currentIndex >= ipList.size()) {
                    index.set(0);
                    currentIndex = 0;
                }
                serverIP = (String) ipList.get(currentIndex);
                if (serverIP != null ){
                    //zk中已没有该IP时说明已下线或者有故障
                    if (engineIpSet.contains(serverIP)){
                        //已经初始化过孪生体服务的直接从redis中取出服务器IP返回
                        return Convert.toStr(serverIP);
                    }else{
                        //缓存中有，但该节点在zk中已下线,需要重新在其它节点生成孪生体服务
                        transferServiceflag = true;
                    }
                }
            }
            //没有初始化过孪生体服务时，轮询找一个节点初始化
            //循环完所有IP列表后重置计数
            if (pos >= engineIpSet.size()) {
                pos = 0;
            }
            List<String> engineIpList = engineIpSet.stream().collect(Collectors.toList());
            //可用的引擎服务器IP
            String newServerIP = engineIpList.get(pos);
            pos ++;

            //孪生体服务转移,将有故障的节点上的孪生体服务转移到其它节点
            if (transferServiceflag){
                transferService(requestParamDto, Convert.toStr(serverIP), newServerIP);
            }
            return newServerIP;

        } catch (Exception e) {
            log.error("getServerIP异常,e={}", e);
        }
        return null;
    }

    /**
     * 当前节点不可用时转移服务到其它节点
     * @param requestParamDto
     * @param oldIp 旧节点IP
     * @param newIp 新节点IP
     * @throws Exception
     */
    private void transferService(RequestParamDto requestParamDto, String oldIp, String newIp) throws Exception {
        log.info("{}节点孪生体服务已下线,服务转移到节点{},twinName={}", oldIp, newIp, requestParamDto.getTwinName());
        //在新节点上创建孪生体服务
        String port = requestParamDto.getPort();
        String url = "http://" + newIp + ":" + port + "/kunlun/digitalTwin/create";
        APIResponse apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
        //请求成功时
        if (ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())) {
            if (apiResponse.getData() != null) {
                JSONObject twinResultJsonObj = JSON.parseObject((String) apiResponse.getData());
                //判断执行引擎执行结果状态是否成功,成功时修改孪生体redis缓存
                if (twinResultJsonObj.containsKey("code") && twinResultJsonObj.get("code").equals(StatusConst.ENGINE_SUCCESS_CODE)) {
                    //先删除旧节点缓存
                    deleteTwinRedisCache(requestParamDto, oldIp);
                    //再创建新节点缓存
                    createTwinRedisCache(requestParamDto, newIp);
                }
            }
        }
    }

    /**
     * 删除孪生体服务redis缓存
     */
    private void deleteTwinRedisCache(RequestParamDto requestParamDto, String oldIp) {
        String twinCode = requestParamDto.getTwinCode();

        //删除缓存gateway:twinIp:twinId
        String gatewayTwinIpKey = Const.DIGITAL_TWIN + twinCode;
        IgniteCacheUtil.hashDel(gatewayTwinIpKey, twinCode);

    }

    /**
     * 创建孪生体服务redis缓存
     */
    private void createTwinRedisCache(RequestParamDto requestParamDto, String newIp) {
        String twinCode = requestParamDto.getTwinCode();

        /**
         * 根据twinId获取孪生体服务IP
         * gateway:twinIp:【abilityCenterCode】_【processCode】
         * 改为 gateway:twinIp:twinCode
         */
        String gatewayTwinIpKey = Const.GATEWAY_TWINIP + "twinCode";
        IgniteCacheUtil.addHashValue(gatewayTwinIpKey, twinCode, newIp);

    }

    /**
     * @return
     */
    @Override
    public String getResourceServiceServerIP() {
        return null;
    }

    /**
     * 通过能力中心id和孪生体名字查询服务IP
     *
     * @param abilityCode
     * @param twinCode
     * @return
     */
    @Override
    public String getServerIPByAbilityCodeAndTwinCode(Long abilityCode, String twinCode) {
        return null;
    }

    /**
     * 获取数据源服务Ip
     *
     * @return
     */
    @Override
    public String getDatasourceServiceServerIP(String datasourceInstanceId) {
        return null;
    }

    @Override
    public String getEngineMethodServerIP(EngineMethodInvokeParamDto request) {
        return null;
    }

}
