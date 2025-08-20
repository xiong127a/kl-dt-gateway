package com.zb.kl.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.event.EventProcessor;
import com.zb.kl.kldtmetadata.model.gagteway.SseRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.StreamRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.SubscribeRequestDto;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.service.StreamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 流式对外接口
 *
 */
@Slf4j
@Api(value = "流式对外接口", tags = "流式对外接口")
@RestController
@RequestMapping("/stream")
public class StreamController {

    @Resource
    private StreamService streamService;
    @Resource
    private EventProcessor eventProcessor;

    @PostMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation("建立SSE长连接")
    public SseEmitter sse(@RequestBody SseRequestDto requestBody) {
        log.info("建立sse连接: request={}", JSON.toJSON(requestBody));
        return streamService.createSseConnection(requestBody);
    }

    @PostMapping("/subscribeManage")
    @ApiOperation("订阅管理")
    public APIResponse<String> subscribeManage(@RequestBody SubscribeRequestDto request) {
        log.info("订阅管理: request={}", JSON.toJSON(request));
        String flag = request.getFlag();
        String sessionId = request.getSessionId();
        if (StrUtil.isEmpty(flag)){
            return APIResponse.failure(-1, "入参缺少订阅/取消订阅标志flag(1-订阅;2-取消订阅)");
        }
        if (StrUtil.isEmpty(sessionId)){
            return APIResponse.failure(-1, "入参缺少sessionId");
        }
        if ("1".equals(flag)){
            return streamService.subscribe(request);
        } else if ("2".equals(flag)) {
            return streamService.cancelSubscribe(request);
        }else{
            return APIResponse.failure(-1, "检查订阅/取消订阅标志flag是否正确(1-订阅;2-取消订阅)");
        }
    }

    /*******************************************服务端主动推送-START*****************************************************/
    @PostMapping("/invokeService")
    @ApiOperation("调用方法,结果推送到SSE中")
    public APIResponse<String> invokeService(@RequestBody StreamRequestDto requestBody,
                                      HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        log.info("invokeService: request={}", JSON.toJSON(requestBody));
        return streamService.invokeService(requestBody, httpServletRequest, httpServletResponse);
    }

    @PostMapping("/invokeServiceCallback")
    @ApiOperation("invokeService的同步回调方法")
    public APIResponse<String> invokeServiceCallback(@RequestBody JSONObject requestBody) {
        log.info("invokeServiceCallback: request={}", requestBody);
        return streamService.invokeServiceCallback(requestBody);
    }
    /*******************************************服务端主动推送-END*****************************************************/

    @GetMapping("/heartbeat/{sessionId}")
    @ApiOperation("SSE连接续期接口")
    public APIResponse<String> heartbeat(@PathVariable("sessionId") String sessionId) {
        return streamService.heartbeat(sessionId);
    }

    @PostMapping("/processEventData")
    @ApiOperation("接收事件数据并处理")
    public void processEventData(@RequestBody JSONObject requestBody) {
        String receivedData = requestBody.getString("receivedData");
        String sessionId = requestBody.getString("sessionId");
        eventProcessor.processEventData(receivedData, sessionId);
    }

    @ApiOperation(value = "检查SSE连接", notes = "检查SSE连接")
    @GetMapping(value = "/checkSSEConnections")
    private APIResponse<String> checkSSEConnections() {
        return streamService.checkSSEConnections();
    }

}