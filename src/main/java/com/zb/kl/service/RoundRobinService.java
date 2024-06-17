package com.zb.kl.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.utils.RedisUtil;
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
 * 轮询
 */
@Slf4j
@Service
public class RoundRobinService implements LoadService{

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private OkHttpCli okHttpCli;
    private static final Map<String, AtomicInteger> roundRobinIndexes = new ConcurrentHashMap<>();

    //请求计数
    private static Integer pos = 0;

    /**
     * @return
     */
    @Override
    public String getResourceServiceServerIP() {
        return null;
    }

    /**
     * 使用zk动态获取engine服务器IP
     * @param requestParamDto
     * @return
     */
    @Override
    //public String getServerIP(Long abilityId, Long processCode, String twinId) {
    public String getServerIP(RequestParamDto requestParamDto) {
        Set<String> engineIpSet = ZkServiceDiscoveryImpl.engineIpSet;
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            //查看redis中是否已经初始化过该flowId+twinId的孪生体服务,一级key:dt_cluster_【flowId】,二级key:twinId
            Long abilityId = requestParamDto.getAbilityId();
            Long processCode = requestParamDto.getProcessCode();
            String twinId = requestParamDto.getTwinId();
            /**
             * 一级key=abilityId:processCode
             * hashKey: twinId，value：ip
             */
            //是否需要重新创建孪生体服务标志
            Boolean createServiceflag = false;
            Object ip = redisUtil.getHashValue(Const.GATEWAY_TWINIP + abilityId + "_" + processCode, twinId);
            if (ip != null ){
                if (engineIpSet.contains(ip)){
                    //已经初始化过孪生体服务的直接从redis中取出服务器IP返回
                    return Convert.toStr(ip);
                }else{
                    //缓存中有，但该节点在zk中已下线,需要重新在其它节点生成孪生体服务
                    createServiceflag = true;
                }
            }
            //没有初始化过则轮询取一台机器初始化
            synchronized (pos)
            {
                //循环完所有IP列表后重置计数
                //if (pos >= clusterHosts.size()) {
                if (pos >= engineIpSet.size()) {
                    pos = 0;
                }
                List<String> engineIpList = engineIpSet.stream().collect(Collectors.toList());
                //可用的引擎服务器IP
                serverIP = engineIpList.get(pos);
                pos ++;
            }
            if (createServiceflag){
                //在新节点上创建孪生体服务
                String port = requestParamDto.getPort();
                String url = "http://" + serverIP + ":" + port + "/kunlun/digitalTwin/create";
                APIResponse apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
            }
        } catch (Exception e) {
            log.error("getServerIPV2异常,e={}", e);
        }
        return serverIP;
    }

    /**
     * 通过能力中心id和孪生体名字查询服务IP
     *
     * @param abilityId
     * @param twinName
     * @return
     */
    @Override
    public String getServerIPByAbilityIdAndTwinName(Long abilityId, String twinName) {
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            /**
             * 一级key=gateway:twinService:【能力中心id】_【twinName】
             * hashKey: twinId，value：ip
             */
            Map<Object, Object> hashEntries =  RedisUtil.getHashEntries(Const.GATEWAY_TWINSERVICE + abilityId + "_" + twinName);
            List<Object> ipList = hashEntries.keySet().stream().collect(Collectors.toList());
            if (CollUtil.isEmpty(ipList)){
                return null;
            }

            String key = abilityId + "_" + twinName;
            AtomicInteger index = roundRobinIndexes.computeIfAbsent(key, k -> new AtomicInteger(0));
            // 使用轮询索引获取IP地址
            int currentIndex = index.getAndIncrement();
            // 如果索引超出范围，则重置为0
            if (currentIndex >= ipList.size()) {
                index.set(0);
                currentIndex = 0;
            }
            serverIP = (String) ipList.get(currentIndex);
            System.out.println(serverIP);

        } catch (Exception e) {
            log.error("getServerIPV2异常,e={}", e);
        }
        return serverIP;
    }

    /**
     * 保存孪生体和服务节点的关系
     * @param processCode
     * @param twinId
     * @param serverIP
     */
    /*private void saveDigitalTwinGatewayConfig(Long processCode, String twinId, String serverIP) {
        DigitalTwinGatewayConfig digitalTwinGatewayConfig = new DigitalTwinGatewayConfig();
        digitalTwinGatewayConfigMapper
    }*/

}
