package com.zb.kl.event;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.model.dto.event.DtEvent;
import com.zb.kl.util.OkHttpCli;
import com.zb.kl.util.SseSessionCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class EventProcessor {

    @Resource
    private OkHttpCli okHttpCli;

    /**
     * 接收事件数据
     * @return
     */
    public void receiveEventData(DtEvent dtEvent, String curGatewayIP, String gatewayPort) throws Exception {

        if (null == dtEvent) {
            log.info("接收到的事件数据为空，不处理");
        }

        String receivedData = dtEvent.serialize();

        /**
         * 接收到的消息：{"eventData":{"schema":[{"code":"name","dataType":"String","name":"姓名","description":"","ordinal":0}],"data":[{"name":"李四66"}]},"sourceType":"DigitalTwin","abilityCode":"17060192942944","eventTime":"2025-08-13 16:17:20","sourceEntityCode":"ENTITY_SOFTWARE_1749726906285"}}
         */
        log.info("接收到的事件消息内容：{}}", receivedData);

        String eventCode = dtEvent.getEventCode();
        //根据事件码查询所有sessionId，有多少个sessionId就有多少个客户端在订阅这个事件
        List<String> sessionIdlist = SseSessionCacheUtil.getSessionIdsByEventCode(eventCode);
        if (CollUtil.isEmpty(sessionIdlist)) {
            log.info("没有订阅该事件的客户端,不推送事件内容到SSE连接中");
            return;
        }
        //遍历所有会话进行推送
        for (String sessionId : sessionIdlist) {
            /**
             * 网关可能是集群,需要通过sessionId获取与客户端建立连接的网关实例(IP:端口)
             * SSE连接在当前网关上时，直接发送
             * 不在当前网关㫖调用http给对应网关发送
             */
            String gatewayHost = SseSessionCacheUtil.getGatewayHostBySessionId(sessionId);
            String curGatewayHost = curGatewayIP + ":" + gatewayPort;
            //在当前网关上
            if (gatewayHost.equals(curGatewayHost)){
                log.info("当前网关实例是与客户端建立SSE的网关,直接处理");
                this.processEventData(receivedData, sessionId);
            }else {
                log.info("当前网关实例不是与客户端建立SSE的网关,调用http接口找对应网关处理");
                String url = "http://" + gatewayHost + "/stream/processEventData";
                JSONObject requestParams = new JSONObject();
                requestParams.put("receivedData", receivedData);
                requestParams.put("sessionId", sessionId);
                APIResponse response = okHttpCli.doPostJson(url, requestParams.toJSONString());
                log.info("调用http接口url={},入参={},结果={}", url, requestParams, JSON.toJSON(response));
            }
        }


    }

    /**
     * 处理事件数据
     * @param receivedData
     * @param sessionId
     */
    public void processEventData(String receivedData, String sessionId) {
        try {
            // 通过sessionId查询对应的SSE连接
            SseEmitter sseEmitter = SseSessionCacheUtil.getSSEConnectBySessionId(sessionId);
            if (null != sseEmitter) {
                log.info("向客户端推送数据,sessionId={},receivedData={}", sessionId, receivedData);
                // receivedData：{"eventData":{"schema":[{"code":"name","dataType":"String","name":"姓名","description":"","ordinal":0}],"data":[{"name":"李四66"}]},"sourceType":"DigitalTwin","abilityCode":"17060192942944","eventTime":"2025-08-13 17:22:43","sourceEntityCode":"ENTITY_SOFTWARE_1749726906285","sessionId":"8a55dc8b0a8a47b582bffe6b01f713e1"}
                sseEmitter.send(SseEmitter.event()
                        .name("result")
                        .data(receivedData));
            }
        } catch (Exception e) {
            log.error("处理事件数据异常,e={}", e);
        }
    }

}