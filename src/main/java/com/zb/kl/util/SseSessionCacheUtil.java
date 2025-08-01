package com.zb.kl.util;

import cn.hutool.core.collection.CollUtil;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSE session缓存管理
 */
public class SseSessionCacheUtil {
    // sessionId -> SSE连接（1:1）
    private static final Map<String, SseEmitter> sessionToSSEMap = new ConcurrentHashMap<>();

    // sessionId -> 事件编码列表（1:N）
    private static final Map<String, List<String>> sessionToEventsMap = new ConcurrentHashMap<>();

    // 事件编码 -> sessionId列表（1:N）
    private static final Map<String, List<String>> eventToSessionsMap = new ConcurrentHashMap<>();

    // 添加SSE连接
    public static void addSSEConnection(String sessionId, SseEmitter connection) {
        sessionToSSEMap.put(sessionId, connection);
    }

    // 根据sessionId获取SSE连接
    public static Map<String, SseEmitter> getAllSSEConnection() {
        return sessionToSSEMap;
    }

    // 根据sessionId获取SSE连接
    public static SseEmitter getSSEConnectionBySessionId(String sessionId) {
        return sessionToSSEMap.get(sessionId);
    }

    // 添加事件编码到sessionId
    public static void addEventCode(String sessionId, String eventCode) {
        sessionToEventsMap.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(eventCode);
        eventToSessionsMap.computeIfAbsent(eventCode, k -> new ArrayList<>()).add(sessionId);
    }

    // 获取sessionId对应的事件编码列表
    public static List<String> getEventCodes(String sessionId) {
        return sessionToEventsMap.getOrDefault(sessionId, Collections.emptyList());
    }

    // 根据事件编码获取sessionId
    public static List<String> getSessionIdsByEvent(String eventCode) {
        return eventToSessionsMap.get(eventCode);
    }

    // 移除事件编码
    public static void removeEventCode(String eventCode) {
        List<String> sessionIdList = eventToSessionsMap.remove(eventCode);
        if (CollUtil.isNotEmpty(sessionIdList)) {
            for (String sessionId : sessionIdList) {
                List<String> events = sessionToEventsMap.get(sessionId);
                if (events != null) {
                    events.remove(eventCode);
                    if (events.isEmpty()) {
                        sessionToEventsMap.remove(sessionId);
                    }
                }
            }
        }
    }

    // 清理sessionId的所有数据
    public static void closeSession(String sessionId) {
        // 删除：sessionId -> SSE连接（1:1）
        sessionToSSEMap.remove(sessionId);

        // 删除：sessionId -> 事件编码列表(1:N)
        List<String> events = sessionToEventsMap.remove(sessionId);

        // 删除：事件编码 -> sessionId(1:1)
        if (events != null) {
            events.forEach(eventToSessionsMap::remove);
        }

    }

    // 测试示例
    public static void main(String[] args) {
        String sessionId = "session123";
        SseEmitter connection = new SseEmitter();

        // 添加SSE连接
        SseSessionCacheUtil.addSSEConnection(sessionId, connection);
        System.out.println("SSE连接: " + SseSessionCacheUtil.getSSEConnectionBySessionId(sessionId));

        // 添加事件
        System.out.println("================添加事件===========");
        SseSessionCacheUtil.addEventCode(sessionId, "event1");
        SseSessionCacheUtil.addEventCode(sessionId, "event2");
        System.out.println("事件编码列表: " + SseSessionCacheUtil.getEventCodes(sessionId));
        System.out.println("根据event1查sessionId列表: " + SseSessionCacheUtil.getSessionIdsByEvent("event1"));

        System.out.println("================移除事件event1===========");
        SseSessionCacheUtil.removeEventCode("event1");
        System.out.println("事件编码列表: " + SseSessionCacheUtil.getEventCodes(sessionId));
        System.out.println("根据event1查sessionId列表: " + SseSessionCacheUtil.getSessionIdsByEvent("event1"));

        System.out.println("================清理session===========");
        SseSessionCacheUtil.closeSession(sessionId);
        System.out.println("清理后SSE连接: " + SseSessionCacheUtil.getSSEConnectionBySessionId(sessionId));
        System.out.println("清理后事件编码列表: " + SseSessionCacheUtil.getEventCodes(sessionId));
    }
}
