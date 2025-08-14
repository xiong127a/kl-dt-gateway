package com.zb.kl.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.event.EventProcessor;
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
 * @author qianyue
 * @since 2025-05-20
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
    public SseEmitter sse(@RequestHeader(required = false) String sessionId, @RequestBody JSONObject requestBody) {
        return streamService.createSseConnection(sessionId, requestBody);
    }

    @ApiOperation(value = "检查SSE连接", notes = "检查SSE连接")
    @GetMapping(value = "/checkSSEConnections")
    private APIResponse<String> checkSSEConnections() {
        return streamService.checkSSEConnections();
    }

    // TODO: 待实现
    @ApiOperation(value = "订阅管理", notes = "订阅管理")
    @GetMapping(value = "/eventManage")
    private APIResponse<String> eventManage() {
        //return streamService.eventManage();
        return null;
    }


    @PostMapping("/subscribeManage")
    @ApiOperation("订阅管理")
    public APIResponse<String> subscribeManage(@RequestHeader("sessionId") String sessionId,
                                        @RequestBody SubscribeRequestDto request) {
        log.info("subscribeManage: sessionId={},request={}", sessionId, request);
        String flag = request.getFlag();
        if (flag == null){
            return APIResponse.failure(-1, "入参缺少订阅/取消订阅标志flag(1-订阅;2-取消订阅)");
        }
        if ("1".equals(flag)){
            return streamService.subscribe(sessionId, request);
        } else if ("2".equals(flag)) {
            return streamService.cancelSubscribe(sessionId, request);
        }
        return APIResponse.failure(-1, "检查订阅/取消订阅标志flag是否正确(1-订阅;2-取消订阅)");
    }

    @PostMapping("/invoke")
    @ApiOperation("调用方法,结果推送到SSE中")
    public APIResponse<String> invoke(@RequestHeader("sessionId") String sessionId,
                                      @RequestBody StreamRequestDto requestBody,
                                      HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        log.info("invoke: sessionId={},request={}", sessionId, requestBody);
        return streamService.invoke(sessionId, requestBody, httpServletRequest, httpServletResponse);
    }

    @GetMapping("/heartbeat")
    @ApiOperation("SSE连接续期接口")
    public APIResponse<String> heartbeat(@RequestHeader("sessionid") String sessionId) {
        return streamService.heartbeat(sessionId);
    }

    @PostMapping("/processEventData")
    @ApiOperation("处理事件数据")
    public void processEventData(@RequestBody JSONObject requestBody) {
        String receivedData = requestBody.getString("receivedData");
        String sessionId = requestBody.getString("sessionId");
        eventProcessor.processEventData(receivedData, sessionId);
    }

}