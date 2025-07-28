package com.zb.kl.controller;

import cn.hutool.core.util.IdUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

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

    // sessionid和SSE连接的关联缓存
    private final ConcurrentHashMap<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation("建立SSE长连接")
    public SseEmitter establishSseConnection() {
        // 创建 SseEmitter，设置超时时间为10分
        SseEmitter emitter = new SseEmitter(600000L);

        // 生成唯一sessionid
        String sessionid = IdUtil.fastSimpleUUID();

        // 将 emitter 存入集合中
        emitters.put(sessionid, emitter);

        // 设置连接完成回调
        emitter.onCompletion(() -> {
            emitters.remove(sessionid);
            log.info("SSE 连接已关闭: {}", sessionid);
        });

        // 设置超时回调
        emitter.onTimeout(() -> {
            emitters.remove(sessionid);
            log.info("SSE 连接超时: {}", sessionid);
        });

        // 设置错误回调
        emitter.onError(throwable -> {
            emitters.remove(sessionid);
            log.error("SSE 连接发生错误: {}", sessionid, throwable);
        });

        try {
            // 发送连接确认消息，包含connectionId和sessionId
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(sessionid));
        } catch (IOException e) {
            log.error("发送连接确认消息失败", e);
            emitter.completeWithError(e);
        }

        return emitter;
    }
}