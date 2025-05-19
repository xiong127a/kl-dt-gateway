package com.zb.kl.service;

import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 孪生体方法轮询调用策略
 */
@Slf4j
@Service
public class EngineMethodRoundRobinService implements LoadService{

    private static final Object lock = new Object();
    //请求计数
    private static Integer pos = 0;
    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;


    @Override
    public String getServerIP(RequestParamDto requestParamDto) {
        return null;
    }

    @Override
    public String getResourceServiceServerIP() {
        return null;
    }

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

    /**
     * 使用zk动态获取engine服务器IP
     * @param request
     * @return
     */
    @Override
    public String getEngineMethodServerIP(EngineMethodInvokeParamDto request) {
        Set<String> engineIpSet = zkServiceDiscovery.getEngineIpSet();
        //最终要调用的服务器IP
        String serverIP = null;
        try {
            //轮询取一台机器初始化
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
        } catch (Exception e) {
            log.error("getEngineMethodServerIP异常,e={}", e);
        }
        return serverIP;
    }

}
