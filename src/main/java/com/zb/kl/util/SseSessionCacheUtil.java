package com.zb.kl.util;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Maps;
import com.zb.kl.event.EventProcessor;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SSE session缓存管理
 */
@Slf4j
@Component
public class SseSessionCacheUtil {

    @Resource
    IgniteCacheUtil igniteCacheUtil;
    //当前网关IP
    private static final String gatewayIP = NetUtil.getFirstNonLoopbackAddress(true, false);
    @Value("${server.port}")
    private String gatewayPort;
    
    // 动态生成的网关主机地址，格式为 IP:Port
    private static String gatewayHost;
    
    // 在Spring容器初始化完成后，动态生成gatewayHost
    @PostConstruct
    public void initGatewayHost() {
        gatewayHost = gatewayIP + ":" + gatewayPort;
        log.info("Gateway Host: " + gatewayHost);
    }

    public static String getGatewayHost() {
        return gatewayHost;
    }

    // userId -> sessionId（1:N）
    private static final Map<String, List<String>> userIdToSessionsMap = new ConcurrentHashMap<>();

    // sessionId -> SSE连接（1:1）
    private static final Map<String, SseEmitter> sessionToSSEMap = new ConcurrentHashMap<>();

    // sessionId -> 事件编码列表（1:N）
    private static final Map<String, List<String>> sessionToEventsMap = new ConcurrentHashMap<>();

    // 事件编码 -> sessionId列表（1:N）
    private static final Map<String, List<String>> eventToSessionsMap = new ConcurrentHashMap<>();

    // 会话对应的topic列表 sessionId -> topic列表（1:N）
    private static final Map<String, List<String>> sessionIdToTopicsMap = new ConcurrentHashMap<>();

    //事件订阅者信息：<sessionId+"_"+gatewayHost+"_"+eventCode, EventProcessor> 1:1
    public static Map<String, EventProcessor> eventHandlerCollection = new ConcurrentHashMap<>();

    //sessionId+事件code对应的订阅者 <sessionId#eventCode, 订阅者> 1:1
    private static final Map<String, SubscriptionDefinition> eventCodeSubscription = Maps.newHashMap();

    /**
     * 添加事件订阅者信息
     * @param sessionIdAndEventCode
     * @param subscription
     */
    public static void addSubscription(String sessionIdAndEventCode, SubscriptionDefinition subscription) {
        eventCodeSubscription.put(sessionIdAndEventCode, subscription);
    }

    /**
     * 通过sessionId+事件code获取订阅者信息
     * @param sessionIdAndEventCode
     * @return
     */
    public static SubscriptionDefinition getSubscriptionBySessionAndEventCode(String sessionIdAndEventCode) {
        return eventCodeSubscription.get(sessionIdAndEventCode);
    }

    /**
     * 通过sessionId+事件code删除事件订阅者信息
     * @param sessionIdAndEventCode sessionId#eventCode
     */
    public static void removeSubscriptionBySessionAndEventCode(String sessionIdAndEventCode) {
        eventCodeSubscription.remove(sessionIdAndEventCode);
    }

    /**
     * 添加网关实例(IP:端口)和sessionId关系
     * @param sessionId
     * @return
     */
    public static void addGatewayHostAndSessionId(String sessionId, String gatewayHost) {
        IgniteCacheUtil.addHashValue("sessionGatewayHost", sessionId, gatewayHost);
    }

    public static void deleteGatewayHostAndSessionId(String sessionId) {
        IgniteCacheUtil.hashDel("sessionGatewayHost", sessionId);
    }

    /**
     * 根据sessionId获取网关实例：IP:端口
     * @param sessionId
     * @return
     */
    public static String getGatewayHostBySessionId(String sessionId) {
        return IgniteCacheUtil.getHashValue("sessionGatewayHost", sessionId);
    }

    /**
     * 用户添加新会话/建立SSE连接
     *
     * @param userId
     * @param sessionId
     * @param gatewayHost
     */
    public static void addSessionByUserId(String userId, String sessionId, SseEmitter connection) {
        // 【userId-sessionId】缓存
        userIdToSessionsMap.computeIfAbsent(userId, k -> new ArrayList<>()).add(sessionId);

        // 【sessionId-SSE连接】缓存
        sessionToSSEMap.put(sessionId, connection);

        //sessionGatewayHostMap.put(sessionId, gatewayIp);
        addGatewayHostAndSessionId(sessionId, gatewayHost);
    }

    /**
     * 删除用户会话/断开SSE连接
     * @param userId
     * @param sessionId
     */
    public static void deleteUserSession(String userId, String sessionId) {
        //从用户会话列表中删除指定会话
        List<String> sessionIdList = userIdToSessionsMap.get(userId);
        if (sessionIdList != null) {
            sessionIdList.remove(sessionId);
            if (sessionIdList.isEmpty()) {
                userIdToSessionsMap.remove(userId);
            }
        }
        //删除SSE连接
        sessionToSSEMap.remove(sessionId);

        // 删除【sessionId-网关IP】缓存（Ignite全局缓存）
        //sessionGatewayHostMap.remove(sessionId);
        deleteGatewayHostAndSessionId(sessionId);
    }

    /**
     * 获取所有的用户连接
     * @return
     */
    public static Map<String, List<String>> getAllUserSessions() {
        return userIdToSessionsMap;
    }

    /**
     * 根据sessionId获取SSE连接
     * @param sessionId
     * @return
     */
    public static SseEmitter getSSEConnectBySessionId(String sessionId) {
        return sessionToSSEMap.get(sessionId);
    }

    /**
     * 添加事件编码和sessionId关系
     * @param sessionId
     * @param eventCode
     */
    public static void addSessionIdEventCodeRela(String sessionId, String eventCode) {
        sessionToEventsMap.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(eventCode);
        eventToSessionsMap.computeIfAbsent(eventCode, k -> new ArrayList<>()).add(sessionId);
    }

    /**
     * 删除事件编码和sessionId关系
     * @param sessionId
     * @param eventCode
     */
    public static void deleteSessionIdEventCodeRela(String sessionId, String eventCode) {
        sessionToEventsMap.remove(eventCode);
        eventToSessionsMap.remove(sessionId);
    }

    /**
     * 获取sessionId对应的事件编码列表
     * @param sessionId
     * @return
     */
    public static List<String> getEventCodesBysessionId(String sessionId) {
        return sessionToEventsMap.getOrDefault(sessionId, Collections.emptyList());
    }

    /**
     * 根据事件编码获取sessionId
     * @param eventCode
     * @return
     */
    public static List<String> getSessionIdsByEventCode(String eventCode) {
        return eventToSessionsMap.get(eventCode);
    }

    /**
     * 删除事件编码对应的会话
     * @param eventCode
     */
    public static void removeSessionsByEventCode(String eventCode) {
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

    /**
     * 添加sessionId和topic关系
     * @param sessionId
     * @param topic
     */
    public static void addSessionIdAndTopicRela(String sessionId, String topic) {
        sessionIdToTopicsMap.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(topic);
    }

    /**
     * 获取sessionId对应topic列表
     * @param sessionId
     * @return
     */
    public static List<String> getTopicsBysessionId(String sessionId) {
        return sessionIdToTopicsMap.getOrDefault(sessionId, Collections.emptyList());
    }


    // 清理sessionId的所有数据
    public static void closeUserSession(String userId, String sessionId, String eventCode) {
        // 删除用户的session和SSE连接
        deleteUserSession(userId, sessionId);

        // 删除：sessionId -> 事件编码列表(1:N)
        List<String> events = sessionToEventsMap.remove(sessionId);

        // 删除：事件编码 -> sessionId(1:1)
        if (events != null) {
            events.forEach(eventToSessionsMap::remove);
        }

        //删除事件对应的会话
        removeSessionsByEventCode(eventCode);

        //删除对应的事件处理器
        SseSessionCacheUtil.eventHandlerCollection.remove(sessionId+"_"+gatewayHost+"_"+eventCode);

    }

    @Test
    public void test() {
        String userId = "userId_10001";
        String sessionId1 = "sessionId_10001";
        String sessionId2 = "sessionId_10002";
        String gatewayHost = String.format("%s:%s", "127.0.0.1", "8080");

        System.out.println("================用户建立新会话===========");
        System.out.println(String.format("用户%s建立新会话%s", userId, sessionId1));

        addSessionByUserId(userId, sessionId1, new SseEmitter(100000L));
        System.out.println(String.format("用户%s建立新会话%s", userId, sessionId2));
        addSessionByUserId(userId, sessionId2, new SseEmitter(100000L));

        System.out.println("================添加事件===========");
        SseSessionCacheUtil.addSessionIdEventCodeRela(sessionId1, "event1");
        SseSessionCacheUtil.addSessionIdEventCodeRela(sessionId1, "event2");
        System.out.println("事件编码列表: " + SseSessionCacheUtil.getEventCodesBysessionId(sessionId1));
        System.out.println("根据event1查sessionId列表: " + SseSessionCacheUtil.getSessionIdsByEventCode("event1"));

        System.out.println("================移除事件event1===========");
        SseSessionCacheUtil.removeSessionsByEventCode("event1");
        System.out.println("移除event1后sessionId1的事件编码列表: " + SseSessionCacheUtil.getEventCodesBysessionId(sessionId1));
        System.out.println("根据event1查sessionId列表: " + SseSessionCacheUtil.getSessionIdsByEventCode("event1"));

        System.out.println("================断开会话===========");
        List<String> eventCodeList = SseSessionCacheUtil.getEventCodesBysessionId(sessionId1);
        for (String eventCode : eventCodeList) {
            SseSessionCacheUtil.closeUserSession(userId, sessionId1, eventCode);
        }
        System.out.println(String.format("断开会话后用户%s的会话列表: %s", userId, SseSessionCacheUtil.userIdToSessionsMap.get(userId)));
        System.out.println(String.format("断开连接后会话%s的SSE连接: %s", sessionId1, SseSessionCacheUtil.sessionToSSEMap.get(sessionId1)));
    }

}
