package com.zb.kl.controller;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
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

    @Resource(name = "gatewayThreadPool")
    ThreadPoolTaskExecutor gatewayThreadPool;

    // sessionid和SSE连接的关联缓存
    private final ConcurrentHashMap<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation("建立SSE长连接")
    public SseEmitter createSseConnection() {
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

    @PostMapping("/invoke")
    @ApiOperation("调用方法,结果推送到SSE中")
    public APIResponse<String> sendMessageToSse(@RequestHeader("sessionid") String sessionid,
                                        @RequestBody JSONObject request) {
        SseEmitter emitter = emitters.get(sessionid);
        if (emitter == null) {
            log.warn("未找到session对应的SSE连接: {}", sessionid);
            return APIResponse.failure(-1, "未找到对应的SSE连接");
        }

        gatewayThreadPool.execute(() -> {
            try {
                //TODO 业务处理
                Object result = new Object();
                Thread.sleep(10000);
                result = "处理成功";

                //处理完后发送至SSE连接
                try {
                    emitter.send(SseEmitter.event()
                            .name("result")
                            .data(result));
                    log.info("消息已发送至SSE连接,sessionid={}", sessionid);
                } catch (Exception e) {
                    log.error("发送消息至SSE连接异常,sessionid={}, e={}", sessionid, e);
                    emitters.remove(sessionid);
                    emitter.completeWithError(e);
                }
            } catch (Exception e) {
                log.error("处理异常,e={}", e);
            }
        });

        return APIResponse.success();
    }

}