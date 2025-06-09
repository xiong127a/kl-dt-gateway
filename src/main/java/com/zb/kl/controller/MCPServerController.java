package com.zb.kl.controller;

import com.zb.kl.common.Const;
import com.zb.kl.util.IgniteCacheUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    @ApiOperation(value = "建立SSE连接", notes = "建立SSE连接")
    @GetMapping(value = "/{abilityCode}/{twinCode}/{entityCode}/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> sse(
            @PathVariable("abilityCode") String abilityCode,
            @PathVariable("twinCode") String twinCode,
            @PathVariable("entityCode") String entityCode) {

        // 获取孪生体所在ip
        Map<String, String> engineIpList = IgniteCacheUtil.getHashEntries(Const.DIGITAL_TWIN + twinCode);
        if(engineIpList == null){
            return Flux.error(new RuntimeException("孪生体[" + twinCode + "]不存在"));
        }

        List<String> ipList = engineIpList.keySet().stream().collect(Collectors.toList());
        String engineIp = ipList.get(0);

        String uri = String.format(sseAddress, engineIp, abilityCode, twinCode, entityCode);

        return WebClient.builder().build().get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {})
                .doOnNext(event -> {
                    log.info("Received event: {}", event.event());
                    log.info("Received id: {}", event.id());
                    log.info("Received data: {}", event.data());
                })
                .map(event -> ServerSentEvent.<String>builder()
                        .id(event.id())
                        .event(event.event())
                        .data(event.data())
                        //.data("http://127.0.0.1:8081/" + event.data())
                        .build())
                .doOnError(ex -> log.error("SSE error for twinCode: {}", twinCode, ex))
                .log();
    }

    @ApiOperation(value = "发送MCP消息",notes = "发送MCP消息")
    @PostMapping(value = "/{abilityCode}/{twinCode}/{entityCode}/mcp/message")
    public Mono<String> message(@PathVariable("abilityCode") String abilityCode, @PathVariable("twinCode") String twinCode, @PathVariable("entityCode") String entityCode, @RequestParam("sessionId") String sessionId, @RequestBody String message) {
        // 获取孪生体所在ip
        Map<String, String> engineIpList = IgniteCacheUtil.getHashEntries(Const.DIGITAL_TWIN + twinCode);
        if(engineIpList == null){
            return Mono.error(new RuntimeException("孪生体[" + twinCode + "]不存在"));
        }
        List<String> ipList = engineIpList.keySet().stream().collect(Collectors.toList());
        String engineIp = ipList.get(0);

        String uri = String.format(messageAddress, engineIp, abilityCode, twinCode, entityCode, sessionId);
        return WebClient.builder().build().post()
                .uri(uri)
                .body(BodyInserters.fromValue(message))
                .retrieve()
                .bodyToMono(String.class);
    }

}
