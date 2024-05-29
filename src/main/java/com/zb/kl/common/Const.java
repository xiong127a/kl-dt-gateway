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
    //孪生体服务
    public static final String ROUND_ROBIN = "roundRobin";
    //资源服务
    public static final String RESOURCES_SERVICE_ROUND_ROBIN = "resourcesServiceRoundRobin";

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

    //kl-dt-engine成功状态为100000，不是0
    public static final Integer ENGINE_SUCCESS_CODE = 100000;

}
