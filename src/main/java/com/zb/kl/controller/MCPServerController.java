package com.zb.kl.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * MCP Server 对外接口
 *
 * @author qianyue
 * @since 2025-05-20
 */
@Slf4j
@Api(value = "MCP对外接口",tags = "MCP对外接口")
@RestController
public class MCPServerController {

    @Value("${engine.mcp.sseAddress}")
    private String sseAddress;
    @Value("${engine.mcp.messageAddress}")
    private String messageAddress;

    @ApiOperation(value = "建立SSE连接",notes = "建立SSE连接")
    @GetMapping(value = "/{entityCode}/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sse(@PathVariable("entityCode") String entityCode) {
        String uri = String.format(sseAddress, entityCode);
        return WebClient.builder().build().get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(String.class);
    }

    @ApiOperation(value = "发送MCP消息",notes = "发送MCP消息")
    @PostMapping(value = "/{entityCode}/mcp/message")
    public Mono<String> message(@PathVariable("entityCode") String entityCode, @RequestParam("sessionId") String sessionId, @RequestBody String message) {
        String uri = String.format(messageAddress, entityCode, sessionId);
        return WebClient.builder().build().post()
                .uri(uri)
                .body(BodyInserters.fromValue(message))
                .retrieve()
                .bodyToMono(String.class);
    }
}
