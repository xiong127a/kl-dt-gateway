package com.zb.kl.controller;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.CommonService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @date 2024/11/8 11:20
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/common")
public class CommonController {
    private final CommonService commonService;

    @ApiOperation(value = "获取所有字段类型",notes = "获取所有字段类型")
    @GetMapping("/getAllDataType")
    public Response<List<String>> getAllDataType(Integer type){
        log.info("Gets all field types start...");

        List<String> result = commonService.getAllDataType(type);

        log.info("Gets all field types completed[result={}].",result);

        return Response.success(result);
    }

    @ApiOperation(value = "获取所有字段类型",notes = "获取所有字段类型")
    @GetMapping("/validateStrict")
    public Response<Map<String,Object>> validateStrict(@RequestBody String script){
        try {
            log.info("ValidateStrict[script={}] start...",script);

            Map<String,Object> result = commonService.validateStrict(script);

            log.info("ValidateStrict completed[result={}].",result);

            return Response.success(result);
        }catch (Exception e){
            log.error("ValidateStrict error",e);

            return Response.failure();
        }
    }
}
