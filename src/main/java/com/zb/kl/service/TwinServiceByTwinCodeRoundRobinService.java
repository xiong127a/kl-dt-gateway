package com.zb.kl.service;

import cn.hutool.core.convert.Convert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.common.StatusConst;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.util.IgniteCacheUtil;
import com.zb.kl.util.OkHttpCli;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 孪生体服务轮询调用策略-只用twinId，不用能力中心和线程code
 */
@Slf4j
@Service
public class TwinServiceByTwinCodeRoundRobinService implements LoadService{

    @Resource
    private OkHttpCli okHttpCli;

    private static final Object lock = new Object();
    //请求计数
    private static Integer pos = 0;

    /**
     * 使用zk动态获取engine服务器IP
     * @param requestParamDto
     * @return
     */
    @Override
    public String getServerIP(RequestParamDto requestParamDto) {
        Set<String> engineIpSet = ZkServiceDiscoveryImpl.engineIpSet;
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            //String twinId = requestParamDto.getTwinId();
            String twinCode = requestParamDto.getTwinCode();
            /**
             * 一级key=gateway:twinIp:twinId
             * hashKey: twinId，hashValue：ip
             */
            //是否需要重新创建孪生体服务标志
            Boolean transferServiceflag = false;
            Object ip = IgniteCacheUtil.getHashValue(Const.GATEWAY_TWINIP + "twinCode", twinCode);
            if (ip != null ){
                //zk中已没有该IP时说明已下线或者有故障
                if (engineIpSet.contains(ip)){
                    //已经初始化过孪生体服务的直接从redis中取出服务器IP返回
                    return Convert.toStr(ip);
                }else{
                    //缓存中有，但该节点在zk中已下线,需要重新在其它节点生成孪生体服务
                    transferServiceflag = true;
                }
            }
            //没有初始化过则轮询取一台机器初始化
            synchronized (lock)
            {
                //循环完所有IP列表后重置计数
                if (pos >= engineIpSet.size()) {
                    pos = 0;
                }
                List<String> engineIpList = engineIpSet.stream().collect(Collectors.toList());
                //可用的引擎服务器IP
                serverIP = engineIpList.get(pos);
                pos ++;
            }
            if (transferServiceflag){
                transferService(requestParamDto, Convert.toStr(ip), serverIP);
            }
        } catch (Exception e) {
            log.error("getServerIP异常,e={}", e);
        }
        return serverIP;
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

        //删除缓存【abilityCenterCode】-【twinName】-【processCode】
        /*String key = abilityCenterCode + "-" + twinName + "-" + processCode;
        IgniteCacheUtil.hashDel(key, oldIp);*/

        //删除缓存gateway:twinIp:twinId
        String gatewayTwinIpKey = Const.GATEWAY_TWINIP + "twinCode";
        IgniteCacheUtil.hashDel(gatewayTwinIpKey, twinCode);

        //删除缓存gateway:twinService:【twinCode】
        /*String gatewayTwinserviceKey = Const.GATEWAY_TWINSERVICE + twinCode;
        IgniteCacheUtil.hashDel(gatewayTwinserviceKey, oldIp);*/

        //删除缓存 update_abilityCenterCode_【processCode】_【twinName】
        //改为 update_abilityCenterCode_【twinCode】
        String updateKey = "update_" + twinCode;
        IgniteCacheUtil.hashDel(updateKey, oldIp);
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

        /**
         * 根据twinCode获取孪生体服务IP
         * gateway:twinService:【abilityCenterCode】_【twinName】
         * 改为 gateway:twinService:twinCode
         */
        /*String gatewayTwinserviceKey = Const.GATEWAY_TWINSERVICE + "twinCode";
        IgniteCacheUtil.addHashValue(gatewayTwinserviceKey, newIp, twinCode);*/

        /**
         * 根据twinCode获取孪生体状态
         * update_abilityCenterCode_【processCode】_【twinName】
         * 改为 update_abilityCenterCode_【twinCode】
         */
        String updateKey = "update_" + twinCode;
        IgniteCacheUtil.addHashValue(updateKey, newIp, DigitalTwinStatus.START.getCode());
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

    @Override
    public String getEngineMethodServerIP(EngineMethodInvokeParamDto request) {
        return null;
    }

}
