package com.zb.kl.event;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.model.dto.event.DtEvent;
import com.zb.kl.util.IgniteCacheAble;
import com.zb.kl.util.SpringContextUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.Ignite;
import org.apache.ignite.IgniteMessaging;
import org.apache.ignite.cluster.ClusterGroup;
import org.apache.ignite.lang.IgniteBiPredicate;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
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
    //private static Ignite ignite;

    //private static final IgniteMessaging message;

    private final IgniteMessaging message = SpringContextUtil.getBean(Ignite.class).message(SpringContextUtil.getBean(Ignite.class).cluster().forServers());

    private final IgniteCacheAble igniteCache = SpringContextUtil.getBean(IgniteCacheAble.class);
    /*@Resource
    private IgniteCacheAble igniteCache;*/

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
        // 缓存订阅topic
        subscript.setUuid(ignite.cluster().localNode().id());
        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            // 属性改变事件 key = cacheKey, hashKey = memberCode
            igniteCache.addValue(cacheKey, subscript.getTrigger().getMemberCode(), gatewayHost, subscript);
        } else {
            igniteCache.addValue(cacheKey, gatewayHost, subscript);
        }

        Set<Object> a = igniteCache.getValue(cacheKey);
        System.out.println(a);

        log.info("MatchTree cache subscribe gateway[{}] for Event[{}],  subscriber TwinCode[{}] code[{}] ", gatewayHost, cacheKey, gatewayHost,subscript.getCode());
    }

    public void sendEventToChannel(DtEvent dtEvent) throws Exception {
        Map eventData = getDtEventMap(dtEvent);
        message.sendOrdered(dtEvent.getTopic(), eventData, SEND_TIMEOUT);
        log.info("Send event message[{}] to Topic[{}]", JSONObject.toJSONString(eventData), dtEvent.getTopic());
    }

    public Map getDtEventMap(DtEvent dtEvent) throws Exception {
        Map eventData = BeanUtil.copyProperties(dtEvent, Map.class, "eventData");
        if (null != dtEvent.getEventData()) {
            eventData.put("eventData", JSONUtilities.writeJSON(dtEvent.getEventData().toJSON()));
        }
        return eventData;
    }

    public void sendEventToChannel(DtEvent dtEvent, ClusterGroup clusterGroup) throws Exception {

        if(clusterGroup == null){

            sendEventToChannel(dtEvent);
            return;
        }

        IgniteMessaging assignMessage = ignite.message(clusterGroup);
        if(assignMessage == null){

            assignMessage = message;
        }

        assignMessage.sendOrdered(dtEvent.getTopic(), getDtEventMap(dtEvent), SEND_TIMEOUT);

        log.info("Send event message[{}] to Topic[{}]", JSONObject.toJSONString(getDtEventMap(dtEvent)), dtEvent.getTopic());
    }

    /*public void cancelSubscribe(String topic,DigitalTwin digitalTwin) {
        Map<String, IgniteBiPredicate<UUID, Map<Object, Object>>> map = topicPredicateMap.get(topic);

        if (map == null){
            log.error("Topic[{}] not subscribe message.", topic);
            return;
        }
        IgniteBiPredicate<UUID, Map<Object, Object>> predicate = map.get(String.valueOf(System.identityHashCode(digitalTwin)));
        if (null == predicate) {
            log.error("Topic[{}] not subscribe message.", topic);
            return;
        }

        message.stopLocalListen(topic, predicate);

        log.info("Digital twin cancel subscribe [topic={}] completed.", topic);
    }*/

    public void subscribeEvent(String topic, EventProcessor eventProcessor, EventConsumer<String, String, Map<Object, Object>> eventConsumer) {
        IgniteBiPredicate<UUID, Map<Object, Object>> predicate = (uuid, msg) -> {
            eventConsumer.apply(topic, topic, msg);

            return true;
        };

        message.localListen(topic, predicate);

        Map<String, IgniteBiPredicate<UUID, Map<Object, Object>>> map = topicPredicateMap.get(topic);
        if (map != null){
            map.put(String.valueOf(System.identityHashCode(eventProcessor)), predicate);
        }else {
            map = Maps.newHashMap();
            map.put(String.valueOf(System.identityHashCode(eventProcessor)), predicate);
        }
        topicPredicateMap.put(topic, map);

        log.info("eventProcessor subscribe [topic={}] completed.", eventProcessor, topic);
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
     *
     * @param <T1>
     * @param <T2>
     * @param <T3>
     */
    public interface EventConsumer<T1, T2, T3> extends Serializable {
        void apply(T1 t1, T2 t2, T3 t3);
    }

}
