package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.model.entity.dto.RequestParamDto;
import com.zb.kl.service.RoundRobinService;
import com.zb.kl.util.OkHttpCli;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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

    /*@ApiOperation(value = "网关接口调用",notes = "POST请求测试")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "flowId", value = "流程id", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "twinId", value = "孪生体id", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "method", value = "方法地址(类和方法路径,如test/query,GET时参数拼在后面),", required = true, paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "requestType", value = "调用方式,POST、GET", paramType = "query", dataType = "String"),
            @ApiImplicitParam(name = "params", value = "入参,json字符串", paramType = "query", dataType = "String"),
    })
    @PostMapping("/invoke")
    public APIResponse invoke(@RequestParam("flowId") String flowId,
                              @RequestParam("twinId") String twinId,
                              @RequestParam("method") String method,
                              @RequestParam("requestType") String requestType,
                              @RequestParam(value = "params", required = false) String params) {
        try {
            //轮询获取服务器IP
            String serverIP = roundRobinService.getServerIP(flowId+twinId);
            String url = "http://" + serverIP + "/" + method;
            String result = null;
            //判断是POST还是GET请求
            if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestType)) {
                result = okHttpCli.doPostJson(url, params);
            }else{
                //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                result = okHttpCli.doGet(url);
            }
            //result = "POST请求,twinId="+twinId+"，入参params="+params+"，调用的服务器IP="+serverIP;
            return APIResponse.success(result);

        } catch (Exception e) {
            log.error("invoke->接口调用异常,e={}", e);
            return APIResponse.failure(1, "接口调用异常", e);
        }
    }*/


    @ApiOperation(value = "网关接口调用",notes = "POST请求测试")
    @PostMapping("/invoke")
    public APIResponse invoke(@RequestBody RequestParamDto requestParamDto) {
        try {
            //轮询获取服务器IP
            String serverIP = roundRobinService.getServerIP(requestParamDto.getFlowId()+requestParamDto.getTwinId());
            String url = "http://" + serverIP + "/" + requestParamDto.getMethod();
            String result = null;
            //判断是POST还是GET请求
            if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestParamDto.getRequestType())) {
                result = okHttpCli.doPostJson(url, requestParamDto.getParams());
            }else{
                //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                result = okHttpCli.doGet(url);
            }
            //result = "POST请求,twinId="+twinId+"，入参params="+params+"，调用的服务器IP="+serverIP;
            return APIResponse.success(result);

        } catch (Exception e) {
            log.error("invoke->接口调用异常,e={}", e);
            return APIResponse.failure(1, "接口调用异常", e);
        }
    }

}
