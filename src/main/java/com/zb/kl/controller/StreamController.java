package com.zb.kl.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.util.SseSessionCacheUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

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

    // 定时任务线程池，用于清理无效连接
    private ScheduledExecutorService scheduledExecutorService;

    @PostConstruct
    public void init() {
        // 初始化定时任务，每30秒检查一次连接有效性
        scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();
        scheduledExecutorService.scheduleWithFixedDelay(this::checkSSEConnections, 30, 30, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void destroy() {
        if (scheduledExecutorService != null) {
            scheduledExecutorService.shutdown();
        }
    }

    /**
     * 定时清理无效连接
     */
    private void checkSSEConnections() {
        try {
            Map<String, List<String>> userSessions = SseSessionCacheUtil.getAllUserSessions();
            userSessions.forEach((userId, sessionIds) -> {
                sessionIds.forEach(sessionId -> {
                    SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
                    try {
                        //sseEmitter.send(SseEmitter.event().comment(""));
                        sseEmitter.send(SseEmitter.event().name("ping").data(""));
                    } catch (Exception e) {
                        log.info("检测到无效SSE连接,准备清理,userId={},sessionid={}", userId, sessionId);
                        sseEmitter.complete();
                        SseSessionCacheUtil.closeUserSession(userId, sessionId);
                    }
                });
            });
        } catch (Exception e) {

        }
    }

    @PostMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation("建立SSE长连接")
    public SseEmitter sse(@RequestHeader(required = false) String sessionId, @RequestBody JSONObject requestBody) {
        if (requestBody == null || StrUtil.isEmpty(requestBody.getString("userId"))) {
            SseEmitter emitter = new SseEmitter();
            try {
                emitter.send(SseEmitter.event()
                        .name("error")
                        .data("入参缺少userId"));
            } catch (IOException e) {
                log.error("发送错误消息失败", e);
            } finally {
                emitter.complete();
            }
            return emitter;
        }

        String userId = requestBody.getString("userId");

        SseEmitter emitter;
        sessionId = (sessionId == null || sessionId.isEmpty()) ? IdUtil.fastSimpleUUID() : sessionId;

        // 获取或创建该sessionid对应的连接列表
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter != null){
            emitter = sseEmitter;
        }else{
            // 创建 SseEmitter，设置超时时间为10分钟
            emitter = new SseEmitter(600000L);
            //添加sessionid和SSE连接关联缓存
            SseSessionCacheUtil.addSessionByUserId(userId, sessionId, emitter);
        }

        // 设置连接完成回调
        String finalSessionId = sessionId;
        emitter.onCompletion(() -> {
            SseSessionCacheUtil.closeUserSession(userId, finalSessionId);
            log.info("SSE 连接已关闭: {}", finalSessionId);
        });

        // 设置超时回调
        emitter.onTimeout(() -> {
            SseSessionCacheUtil.closeUserSession(userId, finalSessionId);
            log.info("SSE 连接超时: {}", finalSessionId);
        });

        // 设置错误回调
        emitter.onError(throwable -> {
            SseSessionCacheUtil.closeUserSession(userId, finalSessionId);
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
    public APIResponse<String> sendMessageToSse(@RequestHeader("sessionId") String sessionId,
                                        @RequestBody JSONObject request) {
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter == null) {
            log.warn("未找到session对应的SSE连接: {}", sessionId);
            return APIResponse.failure(-1, "未找到对应的SSE连接");
        }

        if (request == null || StrUtil.isEmpty(request.getString("userId"))){
            return APIResponse.failure(-1, "入参缺少userId");
        }

        String userId = request.getString("userId");

        gatewayThreadPool.execute(() -> {
            try {
                //TODO 业务处理
                Object result = new Object();
                Thread.sleep(10000);
                result = "处理成功";

                //处理完后发送至SSE连接
                try {
                    Object finalResult = result;
                    try {
                        sseEmitter.send(SseEmitter.event()
                                .name("result")
                                .data(finalResult));
                    } catch (Exception e) {
                        log.debug("检测到无效连接，准备移除, sessionId={}", sessionId);
                        sseEmitter.complete();
                        SseSessionCacheUtil.closeUserSession(userId, sessionId);
                    }
                } catch (Exception e) {
                    log.error("发送消息至SSE连接异常,sessionId={}, e={}", sessionId, e);
                    SseSessionCacheUtil.closeUserSession(userId, sessionId);
                }
            } catch (Exception e) {
                log.error("处理异常,e={}", e);
            }
        });

        return APIResponse.success();
    }

    @GetMapping("/heartbeat")
    @ApiOperation("SSE连接续期接口")
    public APIResponse<String> heartbeat(@RequestHeader("sessionid") String sessionId) {
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter == null) {
            log.warn("SSE连接续期失败，未找到session对应的SSE连接: {}", sessionId);
            return APIResponse.failure(-1, "未找到对应的SSE连接");
        }
        
        try {
            // 向连接发送心跳
            try {
                sseEmitter.send(SseEmitter.event()
                        .name("heartbeat")
                        .data("pong"));
            } catch (IOException e) {
                log.error("心跳发送失败，移除失效连接, sessionId={}", sessionId, e);
                sseEmitter.complete();
            }

            log.info("SSE连接续期成功, sessionId={}", sessionId);
            return APIResponse.success("续期成功");
        } catch (Exception e) {
            log.error("SSE连接续期异常, sessionId={}, e={}", sessionId, e);
            return APIResponse.failure(-1, "SSE连接续期失败");
        }
    }

}