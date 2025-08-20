package com.zb.kl.service;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.model.gagteway.SseRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.StreamRequestDto;
import com.zb.kl.kldtmetadata.model.gagteway.SubscribeRequestDto;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface StreamService {

    SseEmitter createSseConnection(SseRequestDto requestBody);

    /**
     * 创建订阅
     *
     * @param request
     * @return
     */
    APIResponse<String> subscribe(SubscribeRequestDto request);

    /**
     * 取消订阅
     *
     * @param request
     * @return
     */
    APIResponse<String> cancelSubscribe(SubscribeRequestDto request);

    APIResponse<String> invokeService(StreamRequestDto request, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse);

    APIResponse<String> heartbeat(String sessionId);

    APIResponse<String> checkSSEConnections();

    APIResponse<String> invokeServiceCallback(JSONObject requestBody);
}