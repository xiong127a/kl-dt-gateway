package com.zb.kl.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.omg.CORBA.ServiceDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Collection;

/**
 * 服务发现 （Springboot 启动成功后 监听服务注册）
 * @author terry
 * @version 1.0
 * @date 2022/5/17 12:43
 */
@Slf4j
@Component
public class ZkServiceDiscoveryImpl implements ApplicationRunner {

    @Autowired
    private CuratorFramework client;
    private ServiceDiscovery<ServiceDetail> serviceDiscovery;

    /**
     * 扫描服务间隔,单位:ms
     */
    private static int scanServiceTime = 10000;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        serviceDiscovery = ServiceDiscoveryBuilder.builder(ServiceDetail.class)
                .client(client)
                .basePath("kl-dt-engine")
                .build();
        serviceDiscovery.start();

        // 每隔三秒获取服务列表
        while (true) {
            Collection<ServiceInstance<ServiceDetail>> services = serviceDiscovery.queryForInstances("kl-dt-engine");
            for(ServiceInstance<ServiceDetail> service : services) {
                log.info("监听服务注册：" + service.getAddress() + ":" + service.getPort());
            }
            Thread.sleep(scanServiceTime);
        }

    }

    /**
     * 查询存活的服务
     * @return
     */
    public Collection<ServiceInstance<ServiceDetail>> queryServices() {
        try {
            return serviceDiscovery.queryForInstances("kl-dt-engine");
        } catch (Exception e) {
            log.error("查询存活的服务异常,e={}", e);
        }
        return null;
    }

}

