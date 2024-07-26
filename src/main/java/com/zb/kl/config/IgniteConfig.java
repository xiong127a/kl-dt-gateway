package com.zb.kl.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.Ignite;
import org.apache.ignite.IgniteCache;
import org.apache.ignite.Ignition;
import org.apache.ignite.configuration.IgniteConfiguration;
import org.apache.ignite.spi.discovery.zk.ZookeeperDiscoverySpi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * ignite配置类
 */
@Slf4j
@Data
@Configuration
public class IgniteConfig {

    private IgniteCache<Object, Object> cache;

    @Value("${ignite.workDirectory}")
    private String igniteWorkDir;

    @Value("${ignite.zkDiscoverySpi.zkConnectionString}")
    private String zkConnectionString;
    @Value("${ignite.zkDiscoverySpi.zkNamespace}")
    private String zkNamespace;
    @Value("${ignite.zkDiscoverySpi.sessionTimeout}")
    private Long sessionTimeout;
    @Value("${ignite.zkDiscoverySpi.joinTimeout}")
    private Long joinTimeout;

    @Bean
    public Ignite igniteInstance() {

        // 创建Ignite实例
        Ignite ignite = Ignition.start(getIgniteConfiguration());

        // 创建redis缓存
        //cache = ignite.getOrCreateCache(getRedisCacheConfiguration());

        return ignite;
    }

    /**
     * 获取Ignite配置
     */
    private IgniteConfiguration getIgniteConfiguration() {
        // 创建Ignite配置实例
        IgniteConfiguration cfg = new IgniteConfiguration();

        // 使用zk发现SPI实例
        ZookeeperDiscoverySpi zkDiscoverySpi = new ZookeeperDiscoverySpi();
        zkDiscoverySpi.setZkConnectionString(zkConnectionString);
        zkDiscoverySpi.setZkRootPath(zkNamespace);
        zkDiscoverySpi.setSessionTimeout(sessionTimeout);
        zkDiscoverySpi.setJoinTimeout(joinTimeout);
        cfg.setDiscoverySpi(zkDiscoverySpi);
        //客户端模式
        cfg.setClientMode(true);

        //设置ignite数据存储区域
        cfg.setWorkDirectory(igniteWorkDir);

        /**
         * metricsLogFrequency：单位ms，控制指标被记录到日志中的频率。默认情况下，Ignite每隔一段时间（默认是30秒）
         * 就会记录一次这些指标。如果你发现这些日志输出过于频繁或者不再需要它们，你可以通过将 metricsLogFrequency 设置为0来禁用这些日志输出
         */
        cfg.setMetricsLogFrequency(0);

        /**
         * 在Apache Ignite中，cfg.setPeerClassLoadingEnabled(true); 这行代码的作用是启用Peer Class Loading特性。
         * Peer Class Loading（PCL）是Ignite的一个重要特性，它允许一个节点加载并分发类到集群中的其他节点。当启用PCL时，如果一个节点需要一个类，但它没有在类路径中找到，那么它会请求集群中其他已经加载了该类的节点将类发送过来。这可以避免在所有节点上手动部署相同的类库，简化了开发和运维工作。
         * 但是，PCL也有一些潜在的风险，比如可能会引入不兼容的类版本，或者恶意代码。因此，在生产环境中使用PCL时，需要确保集群内的所有节点都是可信的，并且有适当的控制机制来防止潜在的安全问题
         */
        cfg.setPeerClassLoadingEnabled(true);
        return cfg;
    }

}
