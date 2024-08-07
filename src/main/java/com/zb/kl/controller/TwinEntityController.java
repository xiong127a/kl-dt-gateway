package com.zb.kl.controller;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.TwinEntityService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @ApiImplicitParam(name = "id", value = "实体id", example = "0fc5295b-c850-4d41-9c20-2473fad8d27b")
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

    @ApiImplicitParam(name = "arrangeTwinIdList", value = "孪生体实体id集合", example = "")
    @ApiOperation(value = "根据编排后的孪生体id集合查询实体总数", notes = "根据编排后的孪生体id集合查询实体总数")
    @PostMapping(value = "/countTwinEntity")
    public Object countTwinEntity(@RequestBody List<String> arrangeTwinIdList) {
        try {
            if (CollUtil.isEmpty(arrangeTwinIdList)) {
                log.error("ArrangeTwinIdList cannot be blank.");

                return Response.failure("ArrangeTwinIdList cannot be blank.");
            }

            log.info("Twin entity countTwinEntity arrangeTwinIdList : {}", arrangeTwinIdList);

            Object result = entityService.countTwinEntity(arrangeTwinIdList);

            log.info("Twin entity countTwinEntity num is [{}].", objectMapper.writeValueAsString(result));

            return result;
        } catch (Exception e) {
            log.error("Count twin entity error.", e);

            return Response.failure(String.format("Count twin entity error. Error reason is [%s]", e.getMessage()));
        }
    }
}
