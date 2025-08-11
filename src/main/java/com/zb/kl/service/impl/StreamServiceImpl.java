package com.zb.kl.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.zb.kl.event.EventProcessor;
import com.zb.kl.event.GatewayIgniteChannel;
import com.zb.kl.event.eventrouting.EventRouter;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.model.gagteway.StreamRequestDto;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.model.dto.event.DtEvent;
import com.zb.kl.service.StreamService;
import com.zb.kl.util.SseSessionCacheUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class StreamServiceImpl implements StreamService {
    //事件处理器
    //private Map<String, IServiceHandler> eventHandlerCollection;
    //private Map<String, EventProcessor> eventHandlerCollection;
    //事件订阅者<事件code, List<事件订阅者>>
    private final Map<String, List<SubscriptionDefinition>> eventCodeSubscriptionsCollection = Maps.newHashMap();
    //private static GatewayIgniteChannel gatewayIgniteChannel;
    @Resource
    private GatewayIgniteChannel gatewayIgniteChannel;

    //当前网关IP
    private static String gatewayIP;
    protected static final ObjectMapper objectMapper = new ObjectMapper();
    @Getter
    private Map<String, SubscriptionDefinition> subscriptionDefinitionMap;
    // 定时任务线程池，用于清理无效连接
    private ScheduledExecutorService scheduledExecutorService;
    @Resource(name = "gatewayThreadPool")
    ThreadPoolTaskExecutor gatewayThreadPool;
    @Resource
    private EventProcessor eventProcessor;

    static {
        /*try {
            gatewayIgniteChannel = Class.forName("com.zb.kl.event.GatewayIgniteChannel").asSubclass(GatewayIgniteChannel.class).getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            log.error("Init GatewayIgniteChannel error.", e);
            throw CommonException.error("Init GatewayIgniteChannel error.", e);
        }*/
        gatewayIP = NetUtil.getFirstNonLoopbackAddress(true, false);
    }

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
     * 创建SSE连接
     * @param sessionId
     * @param requestBody
     * @return
     */
    @Override
    public SseEmitter createSseConnection(String sessionId, JSONObject requestBody) {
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

    /**
     * 发送消息至SSE连接
     * @param sessionId
     * @param request
     * @return
     */
    @Override
    public APIResponse<String> invoke(String sessionId, StreamRequestDto request) {
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter == null) {
            log.warn("未找到session对应的SSE连接: {}", sessionId);
            return APIResponse.failure(-1, "未找到对应的SSE连接");
        }

        if (request == null || StrUtil.isEmpty(request.getUserId())){
            return APIResponse.failure(-1, "入参缺少userId");
        }

        String userId = request.getUserId();

        gatewayThreadPool.execute(() -> {
            try {
                //TODO 业务处理

                //TODO 发送成功后将网关注册到发布订阅匹配树
                this.registerGatewayToSubscribeTree(request, gatewayIP);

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
                        log.error("发送至SSE异常,e={}", e);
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

    /**
     * 将网关作为订阅者注册到发布订阅匹配树
     */
    private void registerGatewayToSubscribeTree(StreamRequestDto request, String gatewayIP) {

        Set<String> subscribedTopics = new HashSet<>();
        try {
            Class<?> clazz = this.getClass();
            if (SseSessionCacheUtil.eventHandlerCollection.containsKey(gatewayIP)) {
                log.warn("本网关:{}已经注册过", gatewayIP);
                return;
            }

            /*if (CollUtil.isEmpty(subscriptionDefinitionMap)) {
                log.warn("网关[{}] 没有订阅者", gatewayIp);
                return;
            }*/

            SubscriptionDefinition subscript = new SubscriptionDefinition();
            //事件触发者/本体
            SubscriptionDefinition.Trigger trigger = new SubscriptionDefinition.Trigger();
            trigger.setTriggerCode(request.getTwinCode());
            trigger.setTriggerType(ModelType.DigitalTwin);
            trigger.setEntitySet(Collections.singletonList(request.getEntityCode()));
            /**
             * 事件接收者/网关
             * "subscriber": {
             * 	"entitySet": [网关IP],
             * 	"entitySetType": "GATEWAY"
             * }
             */
            SubscriptionDefinition.Subscriber subscriber = new SubscriptionDefinition.Subscriber();
            subscriber.setEntitySet(Collections.singletonList(gatewayIP));
            subscriber.setEntitySetType("GATEWAY");

            //事件回调
            SubscriptionDefinition.Callback callback = new SubscriptionDefinition.Callback();

            subscript.setId(IdUtil.fastSimpleUUID());
            subscript.setCode(gatewayIP);
            subscript.setName(gatewayIP);
            //事件code
            subscript.setEventCode(request.getEventCode());
            subscript.setEventName("事件：" + request.getEventCode());
            subscript.setDescription("网关订阅事件：" + request.getEventCode());
            subscript.setEnabled(true);
            subscript.setAsync(false);
            subscript.setTrigger(trigger);
            subscript.setSubscriber(subscriber);
            subscript.setCallback(callback);


            if (!subscript.isEnabled()) {
                log.info("订阅者未启用,退出,订阅code={}", subscript.getCode());
                return;
            }

            EventRouter eventRouter = EventRouter.getInstance();

            //IServiceHandler eventHandler = createEventHandler(subscript, null, clazz, objectMapper);

            String topic = eventRouter.generateTopic(trigger.getTriggerCode(), subscript.getEventCode());

            //一个订阅者对应一个处理器
            //eventHandlerCollection.put(subscript.getCode(), eventHandler);
            SseSessionCacheUtil.eventHandlerCollection.put(subscript.getCode(), eventProcessor);

            //一个事件可能对应多个订阅者
            List<SubscriptionDefinition> subscriptionDefinitions = eventCodeSubscriptionsCollection.computeIfAbsent(subscript.getTrigger().getTriggerCode() + "#" + subscript.getEventCode(), k -> Lists.newArrayList());
            subscriptionDefinitions.add(subscript);

            // 缓存订阅者
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, trigger.getTriggerCode(), subscript.getEventCode());
            //eventRouter.getMatchTree().cacheSubscribe(cacheKey, subscript, this);
            gatewayIgniteChannel.cacheGatewaySubscribe(cacheKey, subscript, gatewayIP);

            /**
             * 注册网关
             */
            if (subscribedTopics.add(topic)) {
                //eventRouter.subscribeGateway(topic, this.getClass());
                this.subscribeGateway(topic, eventProcessor);
            }

        } catch (Exception e) {
            log.error("registerGatewayToSubscribeTree异常,e=", e);
        }
    }

    /**
     * 网关订阅
     * @param topic
     * @param
     */
    public void subscribeGateway(String topic, EventProcessor eventProcessor) {
        //以孪生体粒度向事件总线发起订阅（在订阅回调处理中遍历topic订阅者集合的processEvent方法）
        gatewayIgniteChannel.subscribeEvent(topic, eventProcessor, new GatewayIgniteChannel.EventConsumer<String, String, Map<Object, Object>>() {
            @Override
            public void apply(String s, String s2, Map<Object, Object> msg) {
                log.info("EventProcessor received event message [{}] from Topic[{}].", msg, topic);
                try {
                    DtEvent dtEvent = DtEvent.deserialize(msg);
                    //接收到消息后的处理
                    eventProcessor.processEvent(dtEvent);
                } catch (Exception e) {
                    log.error("EventProcessor process topic [{}] event message[{}] failed.", topic, msg);
                }
            }
        });
    }

    /*protected IServiceHandler createEventHandler(SubscriptionDefinition subscriptDef, IEventProvider eventProvider,
                                                 Class reflectionClass, ObjectMapper objectMapper) throws Exception {
        String processType = subscriptDef.getCallback().getProcessType();

        IServiceHandler handler = null;
        if (ProcessType.JAVA.name().equalsIgnoreCase(processType)) {
            handler = Class.forName("com.zb.kl.handlers.JavaServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        }

        if (null == handler) {
            return null;
        }

        handler.setServiceDefinition(createServiceDefinition(subscriptDef.getCode()));
        handler.setServiceImplementation(createServiceImpl(processType, subscriptDef, objectMapper));

        handler.initialize();

        return handler;
    }*/

    /**
     *  SSE连接续期
     * @param sessionId
     * @return
     */
    @Override
    public APIResponse<String> heartbeat(String sessionId) {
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

    /**
     * 检测所有SSE连接
     * @return
     */
    @Override
    public APIResponse<String> checkSSEConnections() {
        try {
            Map<String, List<String>> userSessions = SseSessionCacheUtil.getAllUserSessions();
            userSessions.forEach((userId, sessionIds) -> {
                sessionIds.forEach(sessionId -> {
                    SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
                    try {
                        //向客户端发送空数据探测是否存活
                        sseEmitter.send(SseEmitter.event().name("ping").data(""));
                    } catch (Exception e) {
                        log.info("检测到无效SSE连接,准备清理,userId={},sessionid={}", userId, sessionId);
                        sseEmitter.complete();
                        SseSessionCacheUtil.closeUserSession(userId, sessionId);
                    }
                });
            });
        } catch (Exception e) {

        };
        return APIResponse.success();
    }
}