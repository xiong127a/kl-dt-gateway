package com.zb.kl.service;

import cn.hutool.core.convert.Convert;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import com.zb.kl.mapper.DigitalTwinGatewayConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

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
    @Resource
    private DigitalTwinGatewayConfigMapper digitalTwinGatewayConfigMapper;

    //请求计数
    private static Integer pos = 0;

    /**
     * 轮询法获取服务器IP-从配置文件中取集群IP列表
     * @param abilityId 能力中心id
     * @param processCode 工作流code
     * @param twinId 孪生体id
     * @return
     */
    @Override
    public String getServerIP(Long abilityId, Long processCode, String twinId) {
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            //查看redis中是否已经初始化过该flowId+twinId的孪生体服务,一级key:dt_cluster_【flowId】,二级key:twinId
            //Object ip = redisUtil.getHashValue(Const.DT_CLUSTER + processCode, twinId);
            /**
             * 一级key=abilityId:processCode
             * hashKey: twinId，value：ip
             */
            Object ip = redisUtil.getHashValue(abilityId+":"+processCode, twinId);
            //已经初始化过的直接取出服务器IP返回
            if (ip != null){
                serverIP = Convert.toStr(ip);
                return serverIP;
            }

            //没有初始化过则轮询取一台机器初始化
            synchronized (pos)
            {
                //循环完所有IP列表后重置计数
                if (pos >= clusterHosts.size()) {
                    pos = 0;
                }
                serverIP = clusterHosts.get(pos);
                pos ++;
            }
            //TODO 将初始化后的孪生体服务IP放入redis中,该代码应该放在初始化孪生体服务成功后
            //redisUtil.hashPut(Const.DT_CLUSTER + processCode, twinId, serverIP);
            //保存孪生体和服务节点的关系，表digital_twin_gateway_config
            //this.saveDigitalTwinGatewayConfig(processCode, twinId, serverIP);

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
