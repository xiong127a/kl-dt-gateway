package com.zb.kl.common;

/**
 * 接口调用结果状态码
 */
public class StatusConst {

    /***************************** 调用引擎服务(kl-dt-engine)状态码-START ****************************************/
    //kl-dt-engine成功状态为100000，不是0
    public static final Integer ENGINE_SUCCESS_CODE = 100000;
    /***************************** 调用引擎服务(kl-dt-engine)状态码-END ****************************************/


    /***************************** 网关状态码-START ****************************************/
    //网关调用成功时
    public static final Integer GATEWAY_SUCCESS_CODE = 0;
    //网关调用超时
    public static final Integer GATEWAY_TIMEOUT_CODE = 200001;
    //网关调用失败时
    public static final Integer GATEWAY_FAIL_CODE = 200002;
    /***************************** 网关状态码-END ****************************************/

}
