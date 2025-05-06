package com.zb.kl.controller;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.CommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @ApiOperation(value = "校验js脚本语法错误", notes = "校验js脚本语法错误")
    @PostMapping("/validate")
    public Response<Map<String, Object>> validateStrict(@RequestBody Map<String,Object> script) {
        try {
            log.info("ValidateStrict[script={}] start...", script);

            if (null == script || null == script.get("script")){
                log.error("ValidateStrict[script={}] error.", script);
                return Response.failure("script is null");
            }

            Map<String, Object> result = commonService.validateStrict(String.valueOf(script.get("script")));

            log.info("ValidateStrict completed[result={}].", result);

            return Response.success(result);
        } catch (Exception e) {
            log.error("ValidateStrict error", e);

            return Response.failure(e.getMessage());
        }
    }
}
