package com.zb.kl.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.event.EventProcessor;
import com.zb.kl.event.GatewayIgniteChannel;
import com.zb.kl.event.eventrouting.EventRouter;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.model.gagteway.SseRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.StreamRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.SubscribeRequestDto;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.model.dto.event.DtEvent;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.StreamService;
import com.zb.kl.util.SseSessionCacheUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class StreamServiceImpl implements StreamService {
    @Resource
    private GatewayIgniteChannel gatewayIgniteChannel;
    //当前网关IP
    private static final String gatewayIP = NetUtil.getFirstNonLoopbackAddress(true, false);
    @Value("${server.port}")
    private String gatewayPort;

    protected static final ObjectMapper objectMapper = new ObjectMapper();
    @Getter
    private Map<String, SubscriptionDefinition> subscriptionDefinitionMap;
    // 定时任务线程池，用于清理无效连接
    private ScheduledExecutorService scheduledExecutorService;
    @Resource(name = "gatewayThreadPool")
    ThreadPoolTaskExecutor gatewayThreadPool;
    @Resource
    private EventProcessor eventProcessor;
    @Resource
    private GatewayService gatewayService;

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
     *
     * @param requestBody
     * @return
     */
    @Override
    public SseEmitter createSseConnection(SseRequestDto requestBody) {
        if (StrUtil.isEmpty(requestBody.getUserId())) {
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

        String userId = requestBody.getUserId();
        String sessionId = requestBody.getSessionId();

        // sessionId不为空时使用传入的,空时生成新的
        sessionId = (sessionId == null || sessionId.isEmpty()) ? IdUtil.fastSimpleUUID() : sessionId;
        SseEmitter emitter;
        // 获取或创建sessionId对应的连接列表
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter != null){
            emitter = sseEmitter;
        }else{
            // 创建 SseEmitter，设置超时时间为10分钟
            emitter = new SseEmitter(600000L);
            //添加sessionId和SSE连接关联缓存
            SseSessionCacheUtil.addSessionByUserId(userId, sessionId, emitter);
        }

        // 设置连接完成回调
        String finalSessionId = sessionId;
        emitter.onCompletion(() -> {
            this.closeUserSession(userId, finalSessionId);
            log.info("SSE 连接已关闭: {}", finalSessionId);
        });

        // 设置超时回调
        emitter.onTimeout(() -> {
            //关闭会话
            this.closeUserSession(userId, finalSessionId);
            log.info("SSE 连接超时: {}", finalSessionId);
        });

        // 设置错误回调
        emitter.onError(throwable -> {
            this.closeUserSession(userId, finalSessionId);
            //this.cancelRegisterGateway(request, finalSessionId, String.format("%s:%s", gatewayIP, gatewayPort));
            log.error("SSE 连接发生错误,sessionId={}", finalSessionId, throwable);
        });

        try {
            // 发送连接确认消息，包含sessionId
            emitter.send(SseEmitter.event()
                    .name("result")
                    .data(finalSessionId));
        } catch (Exception e) {
            log.error("发送连接确认消息失败，客户端可能已断开连接，重新生成新连接: session={}, error={}", finalSessionId, e);
            emitter.complete();
            //如果之前连接不可用，新生成一个新的连接
            SseSessionCacheUtil.deleteUserSession(userId, sessionId);
            // 创建 SseEmitter，设置超时时间为10分钟
            emitter = new SseEmitter(600000L);
            //添加sessionid和SSE连接关联缓存
            SseSessionCacheUtil.addSessionByUserId(userId, sessionId, emitter);
            // 发送连接确认消息，包含sessionId
            try {
                emitter.send(SseEmitter.event()
                        .name("result")
                        .data(finalSessionId));
            } catch (Exception ex) {
                log.error("emitter.send error,e={}", e);
            }
            return emitter;
        }

        return emitter;
    }

    /**
     * 发送消息至SSE连接
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse<String> subscribe(SubscribeRequestDto request) {
        String sessionId = request.getSessionId();
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter == null) {
            log.warn("未找到session对应的SSE连接: {}", sessionId);
            return APIResponse.failure(-1, String.format("未找到sessionId=%s对应的SSE连接", sessionId));
        }

        if (request == null || StrUtil.isEmpty(request.getUserId())){
            return APIResponse.failure(-1, "入参缺少userId");
        }

        String userId = request.getUserId();

        /**
         * 将网关注册到发布订阅匹配树
         * 注册时加上端口号，可能一个服务器上部署多个网关
         *
         */
        return this.registerGatewayToSubscribeTree(request, sessionId, String.format("%s:%s", gatewayIP, gatewayPort));

    }

    /**
     * 取消订阅
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse<String> cancelSubscribe(SubscribeRequestDto request) {
        String sessionId = request.getSessionId();
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        String userId = request.getUserId();

        return this.cancelRegisterGateway(request, sessionId, String.format("%s:%s", gatewayIP, gatewayPort));

    }

    /**
     * 发送消息至SSE连接
     *
     * @param request
     * @param httpServletRequest
     * @param httpServletResponse
     * @return
     */
    @Override
    public APIResponse<String> invokeService(StreamRequestDto request, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        String sessionId = request.getSessionId();
        if (StrUtil.isEmpty(request.getSessionId())){
            return APIResponse.failure(-1, "入参缺少sessionId");
        }
        SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
        if (sseEmitter == null) {
            log.warn("未找到该sessionId对应的SSE连接,sessionId={},请先建立SSE连接", sessionId);
            return APIResponse.failure(-1, String.format("未找到sessionId=%s对应的SSE连接", sessionId));
        }

        String userId = request.getUserId();
        String abilitycode = request.getAbilityCode();
        String twincode = request.getTwinCode();
        String entitycode = request.getEntityCode();
        String servicecode = request.getServiceCode();
        String taskId = request.getTaskId();
        String receiveDataType = request.getReceiveDataType();

        if (StrUtil.isEmpty(userId)){
            return APIResponse.failure(-1, "入参缺少userId");
        }
        if (StrUtil.isEmpty(taskId)){
            return APIResponse.failure(-1, "入参缺少taskId,每次请求使用一个唯一的id");
        }
        if (StrUtil.isEmpty(abilitycode)){
            return APIResponse.failure(-1, "入参缺少abilitycode");
        }
        if (StrUtil.isEmpty(twincode)){
            return APIResponse.failure(-1, "入参缺少twincode");
        }
        if (StrUtil.isEmpty(entitycode)){
            return APIResponse.failure(-1, "入参缺少entitycode");
        }
        if (StrUtil.isEmpty(servicecode)){
            return APIResponse.failure(-1, "入参缺少servicecode");
        }
        //默认为同步接收返回结果
        if (StrUtil.isEmpty(receiveDataType)){
            receiveDataType = "1";
        }

        //异步调用引擎执行服务
        String finalReceiveDataType = receiveDataType;
        gatewayThreadPool.execute(() -> {
            try {
                //调用的方法所需参数
                Map params = request.getParams();
                if (params == null){
                    params = new HashMap();
                }
                params.put("sessionId", sessionId);
                params.put("taskId", taskId);
                params.put("receiveDataType", finalReceiveDataType);
                if ("1".equals(finalReceiveDataType)){
                    /**
                     * 同步调用,网关提供回调接口,引擎使用该接口向网关同步发送数据
                     */
                    String gatewayUrl = String.format("http://%s/kl-dt-gateway/stream/invokeServiceCallback", SseSessionCacheUtil.getGatewayHost());
                    params.put("gatewayUrl", gatewayUrl);
                }else{
                    /**
                     * 异步调用,网关通过事件向引擎发送消息,固定用一个内部的事件code
                     */
                    String eventCode = "gatewayCallBackEvent";
                    //将网关注册到发布订阅匹配树监听事件内容
                    SubscribeRequestDto subscribeRequestDto = new SubscribeRequestDto();
                    subscribeRequestDto.setSessionId(sessionId);
                    subscribeRequestDto.setUserId(userId);
                    subscribeRequestDto.setEventCode(eventCode);
                    subscribeRequestDto.setAbilityCode(abilitycode);
                    subscribeRequestDto.setTwinCode(twincode);
                    subscribeRequestDto.setFlag("1");
                    APIResponse<String> subscribeResponse = this.subscribe(subscribeRequestDto);
                    if (!subscribeResponse.getCode().equals(APIResponse.success().getCode())){
                        log.error("注册网关到发布订阅匹配树异常,入参={},原因={}", JSON.toJSON(subscribeRequestDto), subscribeResponse.getMessage());
                    }else{
                        log.info("注册网关到发布订阅匹配树成功,入参={}", JSON.toJSON(subscribeRequestDto));
                    }
                }
                //调用引擎执行服务
                gatewayService.executeTwinBody(abilitycode, twincode, entitycode, servicecode, params, httpServletRequest, httpServletResponse);
            } catch (Exception e) {
                log.error("调用引擎执行服务异常,e={}", e);
            }
        });

        return APIResponse.success();
    }

    /**
     * 将网关作为订阅者注册到发布订阅匹配树
     */
    private APIResponse<String> registerGatewayToSubscribeTree(SubscribeRequestDto request, String sessionId, String gatewayHost) {
        try {
            if (SseSessionCacheUtil.eventHandlerCollection.containsKey(sessionId+"_"+gatewayHost+"_"+request.getEventCode())) {
                log.warn("该sessionId:{}在网关{}上已经注册过事件{}", sessionId, gatewayHost, request.getEventCode());
                return APIResponse.failure(-1, String.format("该sessionId:%s在网关%s上已经注册过事件%s,无需重复注册", sessionId, gatewayHost, request.getEventCode()));
            }

            SubscriptionDefinition subscript = new SubscriptionDefinition();
            //事件触发者/本体
            SubscriptionDefinition.Trigger trigger = new SubscriptionDefinition.Trigger();
            trigger.setTriggerCode(request.getTwinCode());
            trigger.setTriggerType(ModelType.Gateway);
            //trigger.setEntitySet(Collections.singletonList(request.getEntityCode()));
            /**
             * 事件接收者/网关
             * "subscriber": {
             * 	"entitySet": [网关IP],
             * 	"entitySetType": "GATEWAY"
             * }
             */
            SubscriptionDefinition.Subscriber subscriber = new SubscriptionDefinition.Subscriber();
            subscriber.setEntitySet(Collections.singletonList(gatewayHost));
            subscriber.setEntitySetType("GATEWAY");

            //事件回调
            SubscriptionDefinition.Callback callback = new SubscriptionDefinition.Callback();

            subscript.setId(IdUtil.fastSimpleUUID());
            subscript.setCode(gatewayHost);
            subscript.setName(gatewayHost);
            //事件code
            subscript.setEventCode(request.getEventCode());
            subscript.setEventName("事件：" + request.getEventCode());
            subscript.setDescription("网关订阅事件：" + request.getEventCode());
            subscript.setEnabled(true);
            subscript.setAsync(false);
            subscript.setTrigger(trigger);
            subscript.setSubscriber(subscriber);
            subscript.setCallback(callback);

            //订阅者对应的事件处理器(1:1)
            SseSessionCacheUtil.eventHandlerCollection.put(sessionId+"_"+gatewayHost+"_"+request.getEventCode(), eventProcessor);

            //<sessionId#eventCode, 订阅者> 1:1
            SseSessionCacheUtil.addSubscription(sessionId+"_"+gatewayHost+"_"+request.getEventCode(), subscript);

            /**
             * 网关向发布订阅匹配树注册
             * cacheKey：null_【触发的本体code】_【事件code】，能力中心和事件code不传
             */
            //String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, trigger.getTriggerCode(), subscript.getEventCode());
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, request.getTwinCode(), request.getEventCode());
            gatewayIgniteChannel.cacheGatewaySubscribe(cacheKey, subscript, gatewayHost);

            /**
             * 向ignite注册监听
             */
            //订阅topic：【本体code】#【事件code】
            //String topic = eventRouter.generateTopic(trigger.getTriggerCode(),
            String topic = String.format("%s#%s", request.getTwinCode(), request.getEventCode());
            SseSessionCacheUtil.addSessionIdAndTopicRela(sessionId, topic);
            this.subscribeIgniteConsumer(topic, sessionId+"#"+request.getEventCode(), eventProcessor);

            //缓存事件编码和sessionId关系
            SseSessionCacheUtil.addSessionIdEventCodeRela(sessionId, request.getEventCode());

        } catch (Exception e) {
            log.error("registerGatewayToSubscribeTree异常,e=", e);
        }
        return APIResponse.success();
    }

    /**
     * 将网关从发布订阅匹配树取消注册
     */
    private APIResponse<String> cancelRegisterGateway(SubscribeRequestDto request, String sessionId, String gatewayHost) {
        try {
            //取消ignite监听
            SubscriptionDefinition subscript = SseSessionCacheUtil.getSubscriptionBySessionAndEventCode(sessionId+"_"+gatewayHost+"_"+request.getEventCode());
            if (subscript != null){
                String topic = String.format("%s#%s", request.getTwinCode(), request.getEventCode());
                gatewayIgniteChannel.cancelSubscribe(topic, sessionId+"#"+request.getEventCode());
                //删除<sessionId#eventCode, 订阅者> 1:1
                SseSessionCacheUtil.removeSubscriptionBySessionAndEventCode(sessionId+"#"+request.getEventCode());
            }

            //缓存事件编码和sessionId
            SseSessionCacheUtil.deleteSessionIdEventCodeRela(sessionId, request.getEventCode());

            //删除对应的事件处理器
            SseSessionCacheUtil.eventHandlerCollection.remove(sessionId+"_"+gatewayHost+"_"+request.getEventCode());

            //删除该事件对应的会话
            SseSessionCacheUtil.removeSessionsByEventCode(request.getEventCode());

        } catch (Exception e) {
            log.error("cancelRegisterGateway异常,e={}", e);
            return APIResponse.failure(-1, String.format("取消订阅失败,原因=%s", e));
        }
        return APIResponse.success();
    }

    /**
     * 会话关闭时，将网关从发布订阅匹配树取消注册、取消ignite监听、删除相关缓存
     */
    private void closeUserSession(String userId, String sessionId) {
        try {
            //将sessionId关联的所有事件查出,取消监听
            List<String> eventCodeList = SseSessionCacheUtil.getEventCodesBysessionId(sessionId);
            for (String eventCode : eventCodeList) {
                //获取对应订阅者
                SubscriptionDefinition subscript = SseSessionCacheUtil.getSubscriptionBySessionAndEventCode(sessionId+"_"+eventCode);
                if (subscript != null){
                    //通过sessionId查询topic
                    List<String> topicList = SseSessionCacheUtil.getTopicsBysessionId(sessionId);
                    for (String topic : topicList) {
                        //取消ignite监听
                        gatewayIgniteChannel.cancelSubscribe(topic, sessionId+"#"+eventCode);
                    }
                    //删除<sessionId#eventCode, 订阅者> 1:1
                    SseSessionCacheUtil.removeSubscriptionBySessionAndEventCode(sessionId+"#"+eventCode);

                    //删除相关缓存
                    SseSessionCacheUtil.closeUserSession(userId, sessionId, eventCode);
                }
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
    public void subscribeIgniteConsumer(String topic, String sessionIdAndEventCode, EventProcessor eventProcessor) {
        //以孪生体粒度向事件总线发起订阅（在订阅回调处理中遍历topic订阅者集合的processEvent方法）
        gatewayIgniteChannel.subscribeEventConsumer(topic, sessionIdAndEventCode, new GatewayIgniteChannel.EventConsumer<String, String, Map<Object, Object>>() {
            @Override
            public void apply(String s, String s2, Map<Object, Object> msg) {
                log.info("EventProcessor received event message [{}] from Topic[{}].", msg, topic);
                try {
                    DtEvent dtEvent = DtEvent.deserialize(msg);
                    //接收到消息后的处理
                    eventProcessor.receiveEventData(dtEvent, gatewayIP, gatewayPort);
                } catch (Exception e) {
                    log.error("EventProcessor process topic [{}] event message[{}] failed.", topic, msg);
                }
            }
        });
    }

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
            return APIResponse.failure(-1, String.format("未找到sessionId=%s对应的SSE连接", sessionId));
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
                        this.closeUserSession(userId, sessionId);
                    }
                });
            });
        } catch (Exception e) {

        };
        return APIResponse.success();
    }

    /**
     * @param receivedData
     * @return
     */
    @Override
    public APIResponse<String> invokeServiceCallback(JSONObject receivedData) {
        try {
            log.info("invokeServiceCallback: request={}", receivedData);
            String sessionId = receivedData.getString("sessionId");
            if (StrUtil.isEmpty(sessionId)){
                log.info("回调数据中没有sessionId");
                return APIResponse.failure(-1, "回调数据中没有sessionId");
            }
            SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
            if (null != sseEmitter) {
                log.info("向客户端推送数据,sessionId={},推送内容={}", sessionId, receivedData);
                sseEmitter.send(SseEmitter.event()
                        .name("result")
                        .data(receivedData));
            }
        } catch (Exception e) {
            log.error("invokeServiceCallback异常,e=", e);
        }
        return APIResponse.success();
    }
}