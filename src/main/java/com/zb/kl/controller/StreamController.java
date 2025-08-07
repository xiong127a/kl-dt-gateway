package com.zb.kl.controller;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.service.StreamService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;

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

    @PostMapping("/invoke")
    @ApiOperation("调用方法,结果推送到SSE中")
    public APIResponse<String> sendMessageToSse(@RequestHeader("sessionId") String sessionId,
                                        @RequestBody JSONObject request) {
        return streamService.sendMessageToSse(sessionId, request);
    }

    @GetMapping("/heartbeat")
    @ApiOperation("SSE连接续期接口")
    public APIResponse<String> heartbeat(@RequestHeader("sessionid") String sessionId) {
        return streamService.heartbeat(sessionId);
    }

}