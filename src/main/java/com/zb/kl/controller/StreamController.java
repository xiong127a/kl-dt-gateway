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
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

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

    // sessionid和SSE连接列表的关联缓存
    private final ConcurrentHashMap<String, List<SseEmitter>> sessionEmittersMap = new ConcurrentHashMap<>();

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation("建立SSE长连接")
    public SseEmitter createSseConnection(@RequestHeader(required = false) String sessionid) {
        // 创建 SseEmitter，设置超时时间为10分钟
        SseEmitter emitter = new SseEmitter(600000L);

        // 如果没有提供sessionid，则生成唯一sessionid
        // 修复: 使用final变量确保在lambda表达式中使用的是final或effectively final变量
        final String finalSessionId = (sessionid == null || sessionid.isEmpty()) ? IdUtil.fastSimpleUUID() : sessionid;

        // 获取或创建该sessionid对应的连接列表
        List<SseEmitter> emitterList = sessionEmittersMap.computeIfAbsent(finalSessionId, k -> new CopyOnWriteArrayList<>());

        // 将 emitter 添加到列表中
        emitterList.add(emitter);

        // 设置连接完成回调
        emitter.onCompletion(() -> {
            emitterList.remove(emitter);
            if (emitterList.isEmpty()) {
                sessionEmittersMap.remove(finalSessionId);
            }
            log.info("SSE 连接已关闭: {}, 当前session连接数: {}", finalSessionId, emitterList.size());
        });

        // 设置超时回调
        emitter.onTimeout(() -> {
            emitterList.remove(emitter);
            if (emitterList.isEmpty()) {
                sessionEmittersMap.remove(finalSessionId);
            }
            log.info("SSE 连接超时: {}, 当前session连接数: {}", finalSessionId, emitterList.size());
        });

        // 设置错误回调
        emitter.onError(throwable -> {
            emitterList.remove(emitter);
            if (emitterList.isEmpty()) {
                sessionEmittersMap.remove(finalSessionId);
            }
            log.error("SSE 连接发生错误: {}", finalSessionId, throwable);
        });

        try {
            // 发送连接确认消息，包含sessionId
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(finalSessionId));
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
        List<SseEmitter> emitterList = sessionEmittersMap.get(sessionid);
        if (emitterList == null || emitterList.isEmpty()) {
            log.warn("未找到session对应的SSE连接: {}", sessionid);
            return APIResponse.failure(-1, "未找到对应的SSE连接");
        }

        gatewayThreadPool.execute(() -> {
            try {
                //TODO 业务处理
                Object result = new Object();
                Thread.sleep(10000);
                result = "处理成功";

                //处理完后发送至所有SSE连接
                try {
                    for (SseEmitter emitter : emitterList) {
                        emitter.send(SseEmitter.event()
                                .name("result")
                                .data(result));
                    }
                    log.info("消息已发送至{}个SSE连接,sessionid={}", emitterList.size(), sessionid);
                } catch (Exception e) {
                    log.error("发送消息至SSE连接异常,sessionid={}, e={}", sessionid, e);
                    // 移除所有失效连接
                    sessionEmittersMap.remove(sessionid);
                    for (SseEmitter emitter : emitterList) {
                        emitter.completeWithError(e);
                    }
                }
            } catch (Exception e) {
                log.error("处理异常,e={}", e);
            }
        });

        return APIResponse.success();
    }

    @GetMapping("/heartbeat")
    @ApiOperation("SSE连接续期接口")
    public APIResponse<String> heartbeat(@RequestHeader("sessionid") String sessionid) {
        List<SseEmitter> emitterList = sessionEmittersMap.get(sessionid);
        if (emitterList == null || emitterList.isEmpty()) {
            log.warn("SSE连接续期失败，未找到session对应的SSE连接: {}", sessionid);
            return APIResponse.failure(-1, "未找到对应的SSE连接");
        }
        
        try {
            // 向所有连接发送心跳
            for (SseEmitter emitter : emitterList) {
                emitter.send(SseEmitter.event()
                        .name("heartbeat")
                        .data("pong"));
            }
            log.info("SSE连接续期成功, sessionid={}, 连接数={}", sessionid, emitterList.size());
            return APIResponse.success("续期成功");
        } catch (Exception e) {
            log.error("SSE连接续期异常, sessionid={}, e={}", sessionid, e);
            sessionEmittersMap.remove(sessionid);
            return APIResponse.failure(-1, "SSE连接续期失败");
        }
    }

}