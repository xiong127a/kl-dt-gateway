package com.zb.kl.common;

/**
 * 常量类
 */
public class Const {

    //接口调用方式
    public static final String REQUEST_TYPE_POST = "POST";
    public static final String REQUEST_TYPE_GET = "GET";

    //redis,存储初始化后的孪生体服务所在机器IP
    public static final String DT_CLUSTER = "dt_gateway_cluster_";

    /**
     * 网关负载均衡策略
     */
    public static final String ROUND_ROBIN = "roundRobin";

    /**
     * 网关中执行器服务器的IP
     */
    public static final String GATEWAY_TWINIP = "gateway:twinIp:";

}
