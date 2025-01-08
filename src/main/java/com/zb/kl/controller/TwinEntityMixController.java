package com.zb.kl.controller;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.model.entity.EntityStartMix;
import com.zb.kl.service.TwinEntityMixService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @date 2024/12/25 17:04
 * @author chenghuikang
 * @version 1.0
 * @description 实体融合/拆分 控制器
 **/

@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/entityMix")
public class TwinEntityMixController {
    private final TwinEntityMixService twinEntityMixService;

    @ApiOperation(value = "组织待融合实体", notes = "组织待融合实体")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "primaryEntityCode", value = "主实体编码", required = true),
            @ApiImplicitParam(name = "secondaryEntityCode", value = "副实体编码", required = true)
    })
    @GetMapping(value = "/buildWaitMixEntity")
    public Response<EntityStartMix> buildWaitMixEntity(String primaryEntityCode, String secondaryEntityCode) {
        try {
            log.info("Primary entity[primaryEntityCode={}] and secondary entity[secondaryEntityCode={}] to be fused.", primaryEntityCode, secondaryEntityCode);

            EntityStartMix result = twinEntityMixService.buildWaitMixEntity(primaryEntityCode, secondaryEntityCode);

            log.info("Construct the entity data results to be fused[result={}]", result);

            return Response.success(result);
        } catch (Exception e) {
            log.error("Failed to build the entity data to be fused.", e);

            return Response.failure(e.getMessage());
        }
    }
}
