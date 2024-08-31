package com.zb.kl.controller;

import com.alibaba.fastjson.JSON;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.entity.dto.ResourcesServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.ServiceExecuteDto;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.GatewayServiceV2;
import com.zb.kl.util.FileUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.util.Map;

@Slf4j
@Api(value = "网关接口",tags = "网关接口")
@RestController
@RequestMapping("/gateway")
public class GatewayController {

    @Resource
    private GatewayService gatewayService;

    @Resource
    private GatewayServiceV2 gatewayServiceV2;

    /**
     *
     * 数字线程执行时通过网关调用接口
     * @param requestParamDto
     * {
     *   "flowId": 101,
     *   "method": "demo/digitalTwin/create",
     *   "port": "7667",
     *   "params": "{\"flowId\":1,\"twinId\":\"DigitalTwin-2\",\"twinName\":\"twinbody2\"}",
     *   "requestType": "POST",
     *   "twinId": "1001"
     * }
     * @return
     * {
     *   "code": 0,
     *   "success": true,
     *   "failed": false,
     *   "msg": "请求成功！",
     *   "data": "" //返回数据从data中取
     * }
     */
    @ApiOperation(value = "网关接口调用",notes = "POST请求测试")
    @PostMapping("/invoke")
    public APIResponse invoke(@RequestBody RequestParamDto requestParamDto) {
        return gatewayService.invoke(requestParamDto);
    }

    /**
     *
     * 孪生体库执行时通过网关调用接口
     * @param serviceExecuteDto
     * {
     * 	"abilityId": "12771259453344",
     * 	"twinId": "25d8b6a085d14270b78b152a9852079c_12771259453344",
     * 	"twinName": "demo_twin",
     * 	"serviceName": "getAspectValues",
     * 	"entityId": "demo_twin202405101650",
     * 	"engineParams": {
     *      "propertyName": "flightPath"
     *   }
     * }
     * @return
     * {"code":0,"success":true,"failed":false,"msg":"请求成功！","data":{"schema":[{"dataType":"STRING","name":"showName","description":"AspectModel show name","order":0},{"dataType":"DOUBLE","name":"latitude","description":"latitude","order":0},{"dataType":"STRING","name":"name","description":"AspectModel name","order":0},{"dataType":"STRING","name":"flightId","description":"flightId","order":0},{"dataType":"STRING","name":"description","description":"AspectModel description","order":0},{"dataType":"DOUBLE","name":"longitude","description":"longitude","order":0},{"dataType":"DOUBLE","name":"height","description":"height","order":0}],"data":[{"latitude":3,"flightId":"d","longitude":3,"height":3}]}}
     *
     */
    @ApiOperation(value = "调用孪生体服务执行方法",notes = "调用孪生体方法")
    @PostMapping("/executeTwinBody")
    public APIResponse executeTwinBody(@RequestBody ServiceExecuteDto serviceExecuteDto) {
        return gatewayService.executeTwinBody(serviceExecuteDto);
    }

    /**
     *
     * @param resourcesServiceExecuteDto
     * {
     * 	"resourceName": "EncryptionServices",
     * 	"serviceName": "encrypt",
     * 	"engineParams": {
     * 		"data": "12345"
     * 	    }
     * }
     * @return
     * {
     *   "code": 0,
     *   "success": true,
     *   "failed": false,
     *   "msg": "请求成功！",
     *   "data": "{\"code\":100000,\"data\":{\"schema\":[{\"dataType\":\"STRING\",\"name\":\"result\",\"order\":0}],\"data\":[{\"result\":\"sMGUPYw8ywhIVLQHgvGz4A==\"}]},\"message\":\"请求成功\"}"
     * }
     */
    @ApiOperation(value = "调用资源服务执行方法",notes = "调用资源服务执行方法")
    @PostMapping("/executeResources")
    public APIResponse executeResources(@RequestBody ResourcesServiceExecuteDto resourcesServiceExecuteDto) {
        return gatewayService.executeResources(resourcesServiceExecuteDto);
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
