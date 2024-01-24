package com.zb.kl.controller;

import com.zb.kl.common.Const;
import com.zb.kl.service.RoundRobinService;
import com.zb.kl.util.OkHttpCli;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@Api(value = "网关接口",tags = "网关接口")
@RestController
@RequestMapping("/gateway")
public class GatewayController {

    @Resource
    private OkHttpCli okHttpCli;
    @Resource
    private RoundRobinService roundRobinService;

    @ApiOperation(value = "网关接口",notes = "POST请求测试")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "flowId", value = "流程id", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "twinId", value = "孪生体id", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "url", value = "接口地址", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "requestType", value = "调用方式,POST、GET", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "params", value = "入参,json字符串", paramType = "query", dataType = "String"),
    })
    @PostMapping("/postTest")
    public String postTest(@RequestParam("flowId") String flowId,
                           @RequestParam("twinId") String twinId,
                           @RequestParam("url") String url,
                           @RequestParam("requestType") String requestType,
                           @RequestParam(value = "params", required = false) String params) {
        //轮询获取服务器IP
        String serverIP = roundRobinService.getServerIP(flowId+twinId);

        String result;
        //判断是POST还是GET请求
        if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestType)) {
            result = okHttpCli.doPostJson(serverIP, params);
        }else{
            result = okHttpCli.doGet(serverIP);
        }

        //result = "POST请求,twinId="+twinId+"，入参params="+params+"，调用的服务器IP="+serverIP;

        return result;
    }

}
