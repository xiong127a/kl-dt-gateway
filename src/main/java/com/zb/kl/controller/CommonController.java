package com.zb.kl.controller;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.CommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * @date 2024/11/8 11:20
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Api(tags = "通用控制器")
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/common")
public class CommonController {
    private final CommonService commonService;

    @ApiImplicitParam(name = "type", value = "类型", required = true, dataType = "Integer")
    @ApiOperation(value = "获取所有字段类型", notes = "获取所有字段类型")
    @GetMapping("/getAllDataType")
    public Response<List<String>> getAllDataType(Integer type) {
        log.info("Gets all field types start...");

        List<String> result = commonService.getAllDataType(type);

        log.info("Gets all field types completed[result={}].", result);

        return Response.success(result);
    }

    @ApiImplicitParam(name = "script", value = "脚本", required = true, dataType = "String")
    @ApiOperation(value = "校验js脚本语法错误", notes = "校验js脚本语法错误")
    @PostMapping("/validate")
    public Response<Map<String, Object>> validateStrict(@RequestBody String script) {
        try {
            log.info("ValidateStrict[script={}] start...", script);

            Map<String, Object> result = commonService.validateStrict(script);

            log.info("ValidateStrict completed[result={}].", result);

            return Response.success(result);
        } catch (Exception e) {
            log.error("ValidateStrict error", e);

            return Response.failure(e.getMessage());
        }
    }

    @GetMapping(value = "/dynamic-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> dynamicStream() {
        /*List<Supplier<String>> methods = Arrays.asList(
                () -> { *//* 方法1逻辑 *//*
                    return "Result1";
                },
                () -> { *//* 方法2逻辑 *//*
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    return "Result2";
                },
                () -> { *//* 方法3逻辑 *//*
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    return "Result3";
                }
        );*/

        List<Supplier<String>> methods = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            final int i1 = i;
            methods.add(new Supplier<String>() {
                @Override
                public String get() {
                    return i1 + "";
                }
            });
        }

        return Flux.fromIterable(methods)
                .concatMap(method -> Mono.fromCallable(method::get)
                        .subscribeOn(Schedulers.parallel())
                        .doOnNext(res -> log.info(" 执行完毕: {}", res))
                );
    }
}
