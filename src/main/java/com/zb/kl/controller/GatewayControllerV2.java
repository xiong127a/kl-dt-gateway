package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.service.GatewayServiceV2;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Slf4j
@Api(value = "网关接口V2",tags = "网关接口V2")
@RestController
@RequestMapping("/gatewayV2")
public class GatewayControllerV2 {

    @Resource
    private GatewayServiceV2 gatewayServiceV2;

    @ApiOperation(value = "网关接口调用",notes = "POST请求测试")
    @PostMapping("/invoke")
    public APIResponse invoke(@RequestBody RequestParamDto requestParamDto) {
        return gatewayServiceV2.invoke(requestParamDto);
    }

    /**
     * 孪生体库执行时通过网关调用接口
     * @param abilitycode
     * @param twincode
     * @param entitycode
     * @param servicecode
     * @return
     */
    @ApiOperation(value = "调用孪生体服务执行方法",notes = "调用孪生体方法")
    @PostMapping("/{abilitycode}/twin/{twincode}/entity/{entitycode}/service/{servicecode}")
    public APIResponse executeTwinBody(@PathVariable("abilitycode") Long abilitycode, @PathVariable("twincode") String twincode,
       @PathVariable("entitycode") String entitycode, @PathVariable("servicecode") String servicecode,
       @RequestBody Map<String, Object> params) {
        return gatewayServiceV2.executeTwinBody(abilitycode, twincode, entitycode, servicecode, params);
    }

    /**
     * 调用资源服务执行方法
     * @param resourcecode
     * @param servicecode
     * @return
     */
    @ApiOperation(value = "调用资源服务执行方法",notes = "调用资源服务执行方法")
    @PostMapping("/resource/{resourcecode}/service/{servicecode}")
    public APIResponse executeResources(@PathVariable("resourcecode") String resourcecode, @PathVariable("servicecode") String servicecode,
        @RequestBody Map<String, Object> params) {
        return gatewayServiceV2.executeResources(resourcecode, servicecode, params);
    }

}
