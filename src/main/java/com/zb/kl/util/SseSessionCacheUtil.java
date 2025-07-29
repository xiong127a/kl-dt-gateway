package com.zb.kl.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSE session缓存管理
 */
public class SseSessionCacheUtil {
    // sessionId -> SSE连接
    private static final Map<String, SSEConnection> sessionToSSE = new ConcurrentHashMap<>();

    // sessionId -> 事件编码列表
    private static final Map<String, List<String>> sessionToEvents = new ConcurrentHashMap<>();

    // 事件编码 -> sessionId
    private static final Map<String, String> eventToSession = new ConcurrentHashMap<>();

    // 添加SSE连接
    public static void addSSEConnection(String sessionId, SSEConnection connection) {
        sessionToSSE.put(sessionId, connection);
    }

    // 获取SSE连接
    public static SSEConnection getSSEConnection(String sessionId) {
        return sessionToSSE.get(sessionId);
    }

    // 移除SSE连接
    public static void removeSSEConnection(String sessionId) {
        sessionToSSE.remove(sessionId);
    }

    // 添加事件编码到sessionId
    public static void addEventCode(String sessionId, String eventCode) {
        sessionToEvents.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(eventCode);
        eventToSession.put(eventCode, sessionId);
    }

    // 获取sessionId对应的事件编码列表
    public static List<String> getEventCodes(String sessionId) {
        return sessionToEvents.getOrDefault(sessionId, Collections.emptyList());
    }

    // 根据事件编码获取sessionId
    public static String getSessionIdByEvent(String eventCode) {
        return eventToSession.get(eventCode);
    }

    // 移除事件编码
    public static void removeEventCode(String eventCode) {
        String sessionId = eventToSession.remove(eventCode);
        if (sessionId != null) {
            List<String> events = sessionToEvents.get(sessionId);
            if (events != null) {
                events.remove(eventCode);
                if (events.isEmpty()) {
                    sessionToEvents.remove(sessionId);
                }
            }
        }
    }

    // 清理sessionId的所有数据
    public static void clearSession(String sessionId) {
        // 删除：sessionId -> SSE连接（1:1）
        removeSSEConnection(sessionId);

        // 删除：sessionId -> 事件编码列表(1:N)
        List<String> events = sessionToEvents.remove(sessionId);
        if (events != null) {
            // 删除：事件编码 -> sessionId(1:1)
            events.forEach(eventToSession::remove);
        }

    }

    // 示例SSEConnection类
    public static class SSEConnection {
        private final String id;

        public SSEConnection(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        @Override
        public String toString() {
            return "SSEConnection{id='" + id + "'}";
        }
    }

    // 测试示例
    public static void main(String[] args) {
        String sessionId = "session123";
        SSEConnection connection = new SSEConnection("conn123");

        // 添加SSE连接
        SseSessionCacheUtil.addSSEConnection(sessionId, connection);
        System.out.println("SSE连接: " + SseSessionCacheUtil.getSSEConnection(sessionId));

        // 添加事件
        System.out.println("================添加事件===========");
        SseSessionCacheUtil.addEventCode(sessionId, "event1");
        SseSessionCacheUtil.addEventCode(sessionId, "event2");
        System.out.println("事件编码列表: " + SseSessionCacheUtil.getEventCodes(sessionId));
        System.out.println("根据event1查sessionId: " + SseSessionCacheUtil.getSessionIdByEvent("event1"));

        System.out.println("================移除事件event1===========");
        SseSessionCacheUtil.removeEventCode("event1");
        System.out.println("事件编码列表: " + SseSessionCacheUtil.getEventCodes(sessionId));
        System.out.println("根据event1查sessionId: " + SseSessionCacheUtil.getSessionIdByEvent("event1"));

        System.out.println("================清理session===========");
        SseSessionCacheUtil.clearSession(sessionId);
        System.out.println("清理后SSE连接: " + SseSessionCacheUtil.getSSEConnection(sessionId));
        System.out.println("清理后事件编码列表: " + SseSessionCacheUtil.getEventCodes(sessionId));
    }
}
