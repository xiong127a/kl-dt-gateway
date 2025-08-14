package com.zb.kl.service;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.model.gagteway.StreamRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.SubscribeRequestDto;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface StreamService {

    SseEmitter createSseConnection(String sessionId, JSONObject requestBody);

    /**
     * 创建订阅
     * @param sessionId
     * @param request
     * @return
     */
    APIResponse<String> subscribe(String sessionId, SubscribeRequestDto request);

    /**
     * 取消订阅
     * @param sessionId
     * @param request
     * @return
     */
    APIResponse<String> cancelSubscribe(String sessionId, SubscribeRequestDto request);

    APIResponse<String> invoke(String sessionId, StreamRequestDto request, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse);

    APIResponse<String> heartbeat(String sessionId);

    APIResponse<String> checkSSEConnections();
}