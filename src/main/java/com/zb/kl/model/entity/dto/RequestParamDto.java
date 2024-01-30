package com.zb.kl.model.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 网关请求入参
 */
@Data
public class RequestParamDto implements Serializable {

    //流程id
    private Long flowId;

    //孪生体id
    private String twinId;

    //方法地址(类和方法路径,如test/query,GET时参数拼在后面)
    private String method;

    //调用方式,POST、GET
    private String requestType;

    //POST入参
    private String params;

}
