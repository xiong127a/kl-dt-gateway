package com.zb.kl.service;

import cn.hutool.core.convert.Convert;
import com.zb.kl.common.Const;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 轮询
 */
@Slf4j
@Service
public class RoundRobinService implements LoadService{

    @Resource
    private RedisUtil redisUtil;
    //worker集群IP地址
    @Value("#{'${app.clusterHosts}'.split(',')}")
    private List<String> clusterHosts;

    //请求计数
    private static Integer pos = 0;

    /**
     * 使用zk动态获取engine服务器IP
     * @param abilityId
     * @param processCode
     * @param twinId
     * @return
     */
    @Override
    public String getServerIP(Long abilityId, Long processCode, String twinId) {
        Set<String> engineIpSet = ZkServiceDiscoveryImpl.engineIpSet;
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            //查看redis中是否已经初始化过该flowId+twinId的孪生体服务,一级key:dt_cluster_【flowId】,二级key:twinId
            //Object ip = redisUtil.getHashValue(Const.DT_CLUSTER + processCode, twinId);
            /**
             * 一级key=abilityId:processCode
             * hashKey: twinId，value：ip
             */
            Object ip = redisUtil.getHashValue(Const.GATEWAY_TWINIP + abilityId + "_" + processCode, twinId);
            //已经初始化过的直接取出服务器IP返回
            if (ip != null){
                serverIP = Convert.toStr(ip);
                return serverIP;
            }

            //没有初始化过则轮询取一台机器初始化
            synchronized (pos)
            {
                //循环完所有IP列表后重置计数
                //if (pos >= clusterHosts.size()) {
                if (pos >= engineIpSet.size()) {
                    pos = 0;
                }
                List<String> engineIpList = engineIpSet.stream().collect(Collectors.toList());  ;
                serverIP = engineIpList.get(pos);
                pos ++;
            }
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
