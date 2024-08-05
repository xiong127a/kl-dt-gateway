package com.zb.kl.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.TwinEntityService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @date 2024/8/1 10:06
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/instanceTwin")
public class TwinEntityController {
    private final TwinEntityService entityService;

    private final ObjectMapper objectMapper;

    @ApiOperation(value = "查询孪生体实体列表", notes = "查询孪生体实体列表")
    @GetMapping(value = "/findPage")
    public Object findPage(TwinEntityQuery twinEntityQuery) {
        try {
            log.info("Twin entity findPage twinEntityQuery : [{}]", objectMapper.writeValueAsString(twinEntityQuery));

            Object result = entityService.findPage(twinEntityQuery);

            log.info("Twin entity findPage result [{}]", objectMapper.writeValueAsString(result));

            return result;
        } catch (Exception e) {
            log.error("Page twin entity error.", e);

            return Response.failure(String.format("Page twin entity error. Error reason is [%s]", e.getMessage()));
        }
    }

    @ApiImplicitParam(name = "id", value = "实体id", example = "")
    @ApiOperation(value = "根据实体id删除实体", notes = "根据实体id删除实体")
    @GetMapping(value = "/deleteById")
    public Object deleteById(@RequestParam("id") String id) {
        try {
            log.info("Twin entity deleteById id : [{}]", id);

            Object result = entityService.deleteById(id);

            log.info("Twin entity deleteById completed.");

            return result;
        } catch (Exception e) {
            log.error("Delete by entity id error.", e);

            return Response.failure(String.format("Delete by entity id error. Error reason is [%s]", e.getMessage()));
        }
    }
}
