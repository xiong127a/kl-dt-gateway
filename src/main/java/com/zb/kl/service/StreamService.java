package com.zb.kl.service;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface StreamService {

    SseEmitter createSseConnection(String sessionId, JSONObject requestBody);

    APIResponse<String> sendMessageToSse(String sessionId, JSONObject request);

    APIResponse<String> heartbeat(String sessionId);

    APIResponse<String> checkSSEConnections();
}