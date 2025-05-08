package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.model.dto.DigitalThreadStartDTO;
import com.zb.kl.service.DigitalThreadService;
import io.swagger.annotations.Api;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 数字线程相关
 **/
@Api(value = "数字线程相关接口", tags = "数字线程相关接口")
@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/twin")
public class DigitalThreadController {

    @Resource
    private DigitalThreadService digitalThreadService;

    @Operation(summary = "通过数字线程code执行数字线程", description = "通过数字线程code执行数字线程")
    @PostMapping(value = "startDigitalThreadByCode")
    public APIResponse<Object> startDigitalThreadByCode(@RequestBody DigitalThreadStartDTO request,
                                                        @RequestHeader(name = "X-Trace-Id", required = false) String traceId) {
        log.info("通过数字线程code执行数字线程 [request={}] [traceId={}]", request, traceId);
        return digitalThreadService.startDigitalThreadByCode(request);
    }

}
