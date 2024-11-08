package com.zb.kl.controller;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.CommonService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    @PostMapping("/getAllDataType")
    public Response<List<String>> getAllDataType(Integer type){
        log.info("Gets all field types start...");

        List<String> result = commonService.getAllDataType(type);

        log.info("Gets all field types completed[result={}].",result);

        return Response.success(result);
    }
}
