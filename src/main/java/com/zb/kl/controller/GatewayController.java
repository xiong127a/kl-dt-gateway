package com.zb.kl.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.common.ResponseCode;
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
        try {
            //轮询获取服务器IP
            String serverIP = roundRobinService.getServerIP(requestParamDto.getFlowId()+requestParamDto.getTwinId());
            String method = requestParamDto.getMethod();
            //方法名前带/时去掉,拼URL时会加上,此处带不带/都兼容下
            method = StrUtil.removePrefix(method, "/");
            //端口号,可能有,可能无
            String port = requestParamDto.getPort();
            //拼接后的完整接口URL地址
            String url;
            if (StrUtil.isNotEmpty(port)){
                url = "http://" + serverIP + ":" + port + "/" + method;
            }else{
                url = "http://" + serverIP + "/" + method;
            }
            APIResponse apiResponse = new APIResponse();
            //判断是POST还是GET请求
            try {
                if (Const.REQUEST_TYPE_POST.equalsIgnoreCase(requestParamDto.getRequestType())) {
                    apiResponse = okHttpCli.doPostJson(url, requestParamDto.getParams());
                }else{
                    //GET请求,如:http://192.168.1.53:8081/demo/digitalTwin/create?flowId=1&twinId=DigitalTwin-2
                    apiResponse = okHttpCli.doGet(url);
                }
            } catch (Exception e) {
                log.error("调用外部接口异常,url={},入参={},e={}", url, JSON.toJSON(requestParamDto), e);
                return APIResponse.failure(1, "调用外部接口异常,url="+url+",入参={}"+JSON.toJSON(apiResponse)+",原因="+e);
            }
            //请求不成功时
            if (!ResponseCode.SUCCESS.getCode().equals(apiResponse.getCode())){
                log.error("调用外部接口失败,url={},入参={},结果={}", url, JSON.toJSON(requestParamDto), JSON.toJSON(apiResponse));
                return APIResponse.failure(1, "接口外部调用异常,url="+url+",入参={}"+JSON.toJSON(requestParamDto)+",结果={}"+JSON.toJSON(apiResponse));
            }
            //成功时
            return apiResponse;

        } catch (Exception e) {
            log.error("invoke->接口调用异常,e={}", e);
            return APIResponse.failure(1, "接口调用异常", e);
        }
    }

}
