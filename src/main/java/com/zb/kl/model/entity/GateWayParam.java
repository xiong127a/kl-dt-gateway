package com.zb.kl.model.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @date 2024/5/8 16:46
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Data
public class GateWayParam{
    @ApiModelProperty(value = "能力中心id/项目code", example = "12771259453344", required = true, position = 1)
    private Long abilityId;

    @ApiModelProperty(value = "数字线程code", example = "1154440541120", required = true, position = 1)
    private Long processCode;

    @ApiModelProperty(value = "孪生体id", example = "1001", required = true, position = 2)
    private String twinId;

    @ApiModelProperty(value = "端口号,有时填写", example = "8081", required = false, position = 3)
    private String port;

    @ApiModelProperty(value = "方法地址(类和方法路径,如test/query,GET时参数拼在后面)", example = "/digitalTwin/create", required = true, position = 4)
    private String method;

    @ApiModelProperty(value = "调用方式,POST、GET", example = "POST", required = true, position = 5)
    private String requestType;
}
