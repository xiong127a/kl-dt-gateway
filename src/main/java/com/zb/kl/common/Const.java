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
    //孪生体服务轮询调用策略
    public static final String TWIN_SERVICE_ROUND_ROBIN = "twinServiceRoundRobin";
    //资源服务轮询调用策略
    public static final String RESOURCES_SERVICE_ROUND_ROBIN = "resourcesServiceRoundRobin";
    //engine服务方法轮询调用策略
    public static final String ENGINE_METHOD_ROUND_ROBIN = "engineMethodRoundRobin";

    /**
     *  数字线程中执行孪生体
     *  key=gateway:twinIp:【能力中心id】_【线程code】
     * 	hashKey=twinId   value=IP
     */
    public static final String GATEWAY_TWINIP = "gateway:twinIp:";

    /**
     * 直接调用孪生体
     * key=gateway:twinService:【能力中心id】_【twinName】
     * hashKey=IP   value=【线程code】
     */
    public static final String GATEWAY_TWINSERVICE = "gateway:twinService:";

}
