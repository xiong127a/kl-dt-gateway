package com.zb.kl.model.entity.dto;

import com.zb.kl.model.entity.GateWayParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 网关请求入参
 */
@Data
@ApiModel(value = "网关请求入参", description = "网关请求入参")
public class RequestParamDto implements Serializable {
    @ApiModelProperty(value = "网关需要参数")
    private GateWayParam gateWayParam;

    @ApiModelProperty(value = "POST时的入参,JSON字符串", example = "{\"processCode\":1,\"twinId\":\"DigitalTwin-2\"}", position = 6)
    private String engineParams;

}

