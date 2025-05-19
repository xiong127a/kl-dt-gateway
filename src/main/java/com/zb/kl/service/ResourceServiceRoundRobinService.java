package com.zb.kl.service;

import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Set;

/**
 * 资源服务轮询策略
 */
@Slf4j
@Service
public class ResourceServiceRoundRobinService implements LoadService{

    private static final Object lock = new Object();
    //网关请求计数
    private static Integer pos = 0;
    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    /**
     * 使用zk动态获取engine服务器IP
     * @return
     */
    @Override
    public String getResourceServiceServerIP() {
        //注册的引擎服务器IP
        Set<String> engineIpSet = zkServiceDiscovery.getEngineIpSet();
        //最终调用的服务器IP
        String serverIP = null;
        try {
            ArrayList<String> keyList = new ArrayList<String>();
            keyList.addAll(engineIpSet);

            synchronized (lock)
            {
                //循环完所有IP列表后重置计数
                if (pos >= engineIpSet.size()) {
                    pos = 0;
                }
                serverIP = keyList.get(pos);
                pos ++;
            }
        } catch (Exception e) {
            log.error("getResourceServiceServerIP异常,e={}", e);
        }
        return serverIP;
    }

    /**
     * 获取孪生体服务IP
     *
     * @param requestParamDto
     * @return
     */
    @Override
    public String getServerIP(RequestParamDto requestParamDto) {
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
