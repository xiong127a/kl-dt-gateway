package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.service.GatewayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@Api(value = "网关接口",tags = "网关接口")
@RestController
@RequestMapping("/gateway")
public class GatewayController {

    @Resource
    private GatewayService gatewayService;

    /**
     *
     * 通过网关调用接口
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

}
