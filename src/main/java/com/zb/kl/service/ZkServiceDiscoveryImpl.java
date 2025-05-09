package com.zb.kl.service;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.util.IgniteCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.cache.*;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.omg.CORBA.ServiceDetail;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 服务发现 （Springboot 启动成功后 监听服务注册）
 */
@Slf4j
@Component
public class ZkServiceDiscoveryImpl implements ApplicationRunner {

    public static final String KL_DT_ENGINE = "/kl-dt-engine";
    @Resource
    private CuratorFramework client;
    private ServiceDiscovery<ServiceDetail> serviceDiscovery;

    //engine所在服务器IP列表,使用set去重
    private Set<String> engineIpSet = null;

    private final ReentrantReadWriteLock rwl = new ReentrantReadWriteLock();
    private final Lock r = rwl.readLock();
    private final Lock w = rwl.writeLock();

    //获取引擎集合
    public Set<String> getEngineIpSet() {
        try {
            //加读锁
            r.lock();
            return engineIpSet;
        }finally {
            //释放读锁
            r.unlock();
        }
    }

    /**
     * 初始化 ServiceDiscovery 对象
     */
    @PostConstruct
    public void initServiceDiscovery() {
        serviceDiscovery = ServiceDiscoveryBuilder.builder(ServiceDetail.class)
                .client(client)
                .basePath(KL_DT_ENGINE)
                .build();
        try {
            serviceDiscovery.start();
        } catch (Exception e) {
            log.error("zk-Failed to start ServiceDiscovery", e);
        }
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        //有engine节点上线、下线、更新时重新扫描引擎IP集合
        CuratorCache curatorCache = CuratorCache.build(client, KL_DT_ENGINE);
        curatorCache.listenable().addListener((type, oldData, newData) -> {
            log.info("zk-注册监听到事件: type={}", type);
            if (type == CuratorCacheListener.Type.NODE_CREATED ||
                type == CuratorCacheListener.Type.NODE_CHANGED ||
                type == CuratorCacheListener.Type.NODE_DELETED) {
                updateEngineIpSet();
            }
        });

        curatorCache.start();
        log.info("zk-监听启动,监听路径: {}", KL_DT_ENGINE);
    }

    /**
     * 更新 engineIpSet
     */
    private void updateEngineIpSet() {
        Set<String> newEngineIpSet = new HashSet<>();
        try {
            //加写锁
            w.lock();
            Collection<ServiceInstance<ServiceDetail>> services = serviceDiscovery.queryForInstances(KL_DT_ENGINE);
            for (ServiceInstance<ServiceDetail> service : services) {
                String ip = service.getAddress();
                newEngineIpSet.add(ip);
            }

            // 更新全局 set
            engineIpSet = newEngineIpSet;

            if (engineIpSet.size() > 0) {
                log.info("zk-注册的引擎服务集合engineIpSet={}", JSON.toJSON(engineIpSet));
                IgniteCacheUtil.addSet(Constant.ALIVE_ENGINE_NODE_IP, engineIpSet);
            }
        } catch (Exception e) {
            log.error("zk-Failed to update engineIpSet", e);
        }finally {
            //释放写锁
            w.unlock();
        }
    }
}
