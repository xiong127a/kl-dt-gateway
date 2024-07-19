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

    @Value("${zookeeper.curator.ip}")
    private String zkIps;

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

        /*// 配置Ignite实例的名称
        cfg.setIgniteInstanceName("engineInstance");

        // 设置服务器故障检测超时时间，单位ms,该配置决定了系统检测到服务器故障并停止向其发送请求所需的时间
        cfg.setFailureDetectionTimeout(30000);
        // 设置客户端故障检测超时时间，单位ms,客户端故障检测用于监控与服务端的连接状态，此超时时间决定了检测频率
        cfg.setClientFailureDetectionTimeout(50000);*/

        // 使用zk发现SPI实例
        ZookeeperDiscoverySpi zkDiscoverySpi = new ZookeeperDiscoverySpi();
        zkDiscoverySpi.setZkConnectionString(zkIps);
        zkDiscoverySpi.setSessionTimeout(30_000);
        zkDiscoverySpi.setZkRootPath("/ignite");
        zkDiscoverySpi.setJoinTimeout(10_000);
        cfg.setDiscoverySpi(zkDiscoverySpi);
        //客户端模式
        cfg.setClientMode(true);

        /*// 设置数据存储配置
        DataStorageConfiguration dsCfg = new DataStorageConfiguration()
                .setDefaultDataRegionConfiguration(getDataRegionConfiguration());
        //WAL 段的大小设置为了 512MB。然而，如果你不设置 setWalSegmentSize，Ignite 将继续使用默认的 256MB 大小。这个默认值是在 Ignite 的内部配置中设定的
        //dsCfg.setWalSegmentSize(512 * 1024 * 1024);
        //设置WAL模式，FSYNC, LOG_ONLY, BACKGROUND, 和 NONE，默认是FSYNC,这意味着每次事务提交或数据更改时，相关的日志记录都会被同步到磁盘，以确保数据的持久性和一致性
        dsCfg.setWalMode(WALMode.FSYNC);
        cfg.setDataStorageConfiguration(dsCfg);*/

        //设置ignite数据存储区域
        //cfg.setWorkDirectory("D:\\server\\igniteWorkDir");
        cfg.setWorkDirectory(igniteWorkDir);

        /**
         * metricsLogFrequency：单位ms，控制指标被记录到日志中的频率。默认情况下，Ignite每隔一段时间（默认是30秒）
         * 就会记录一次这些指标。如果你发现这些日志输出过于频繁或者不再需要它们，你可以通过将 metricsLogFrequency 设置为0来禁用这些日志输出
         */
        cfg.setMetricsLogFrequency(30000);

        /**
         * 在Apache Ignite中，cfg.setPeerClassLoadingEnabled(true); 这行代码的作用是启用Peer Class Loading特性。
         * Peer Class Loading（PCL）是Ignite的一个重要特性，它允许一个节点加载并分发类到集群中的其他节点。当启用PCL时，如果一个节点需要一个类，但它没有在类路径中找到，那么它会请求集群中其他已经加载了该类的节点将类发送过来。这可以避免在所有节点上手动部署相同的类库，简化了开发和运维工作。
         * 但是，PCL也有一些潜在的风险，比如可能会引入不兼容的类版本，或者恶意代码。因此，在生产环境中使用PCL时，需要确保集群内的所有节点都是可信的，并且有适当的控制机制来防止潜在的安全问题
         */
        cfg.setPeerClassLoadingEnabled(true);
        return cfg;
    }

}
