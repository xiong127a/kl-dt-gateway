package com.zb.kl.event;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.util.IgniteCacheAble;
import com.zb.kl.util.SpringContextUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.Ignite;
import org.apache.ignite.IgniteMessaging;
import org.apache.ignite.lang.IgniteBiPredicate;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * ignite消息
 */
@Data
@Slf4j
@DependsOn("springContextUtil")
@Component
public class GatewayIgniteChannel {
    private static final long SEND_TIMEOUT = 3 * 1000L;
    private static final Ignite ignite = SpringContextUtil.getBean(Ignite.class);
    private final IgniteMessaging message = SpringContextUtil.getBean(Ignite.class).message(SpringContextUtil.getBean(Ignite.class).cluster().forServers());
    private final IgniteCacheAble igniteCache = SpringContextUtil.getBean(IgniteCacheAble.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, SubscribeEventPredicate> predicateMap = Maps.newHashMap();
    private final Map<String,Map <String,IgniteBiPredicate<UUID, Map<Object, Object>>>> topicPredicateMap = Maps.newHashMap();

    /***
     * 缓存订阅与事件绑定关系
     * @param cacheKey
     * @param subscript
     * @param gatewayHost 网关IP:端口
     */
    public void cacheGatewaySubscribe(String cacheKey, SubscriptionDefinition subscript, String gatewayHost){
        subscript.setUuid(ignite.cluster().localNode().id());
        //属性变化/更新事件
        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            // 属性改变事件 key = cacheKey, hashKey = memberCode
            igniteCache.addValue(cacheKey, subscript.getTrigger().getMemberCode(), gatewayHost, subscript);
        } else {
            igniteCache.addValue(cacheKey, gatewayHost, subscript);
        }

        Set<Object> matchTree = igniteCache.getValue(cacheKey);
        log.info("注册到{}上的注册者有{}", cacheKey, JSON.toJSON(matchTree));

        log.info("注册网关到发布订阅匹配树成功,网关实例：[{}],cacheKey=[{}],事件code=[{}] ", gatewayHost, cacheKey, subscript.getEventCode());
    }

    /**
     * Ignite 创建订阅
     * @param topic
     * @param sessionIdAndEventCode
     * @param eventConsumer
     */
    public void subscribeEventConsumer(String topic, String sessionIdAndEventCode, EventConsumer<String, String, Map<Object, Object>> eventConsumer) {
        IgniteBiPredicate<UUID, Map<Object, Object>> predicate = (uuid, msg) -> {
            eventConsumer.apply(topic, topic, msg);

            return true;
        };

        //监听ignite消息
        message.localListen(topic, predicate);

        Map<String, IgniteBiPredicate<UUID, Map<Object, Object>>> map = topicPredicateMap.get(topic);
        if (map != null){
            map.put(sessionIdAndEventCode, predicate);
        }else {
            map = Maps.newHashMap();
            map.put(sessionIdAndEventCode, predicate);
        }
        topicPredicateMap.put(topic, map);

        log.info("[{}] subscribe [topic={}] completed.", sessionIdAndEventCode, topic);
    }

    /**
     * 取消订阅
     * @param topic
     * @param sessionIdAndEventCode
     */
    public void cancelSubscribe(String topic, String sessionIdAndEventCode) {
        Map<String, IgniteBiPredicate<UUID, Map<Object, Object>>> map = topicPredicateMap.get(topic);

        if (map == null){
            log.error("Topic[{}]没有在订阅消息,无需取消订阅", topic);
            return;
        }
        IgniteBiPredicate<UUID, Map<Object, Object>> predicate = map.get(sessionIdAndEventCode);
        if (null == predicate) {
            log.error("Topic[{}]没有在订阅消息,无需取消订阅", topic);
            return;
        }

        //取消监听ignite消息
        message.stopLocalListen(topic, predicate);

        log.info("网关取消订阅成功,topic={},sessionIdAndEventCode={}", topic, sessionIdAndEventCode);
    }

    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    static class SubscribeEventPredicate {
        private String eventId;
        private IgniteBiPredicate<UUID, Map<Object, Object>> igniteBiPredicate;
    }

    /**
     * 事件监听者
     * @param <T1>
     * @param <T2>
     * @param <T3>
     */
    public interface EventConsumer<T1, T2, T3> extends Serializable {
        void apply(T1 t1, T2 t2, T3 t3);
    }

}
