package com.zb.kl.controller;

import cn.hutool.core.bean.BeanUtil;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.EntityRelationDto;
import com.zb.kl.kldtcommons.entity.dto.EntityServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetPropertyValuesDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetRelationDto;
import com.zb.kl.service.GatewayService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @date 2024/9/10 14:11
 * @author chenghuikang
 * @version 1.0
 * @description
 **/


@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/twin")
public class TwinController {
    private final GatewayService gatewayService;

    //**************************************************属性值相关====START***************************************************//
    @ApiOperation(value = "获取实体所有属性值", notes = "获取实体所有属性值")
    @PostMapping("/getAllValues")
    public APIResponse getAllValues(@RequestBody EntityServiceExecuteDto serviceExecuteDto) {
        log.info("Twin execute method getAllValues [RequestBody={}] start...", serviceExecuteDto);

        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "getAllValues", requestRequestParams);

        log.info("Twin execute method getAllValues [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "实体基本属性批量赋值", notes = "实体基本属性批量赋值")
    @PostMapping("/setPropertyValues")
    public APIResponse setPropertyValues(@RequestBody EntitySetPropertyValuesDto serviceExecuteDto) {
        log.info("Twin execute method setPropertyValues [RequestBody={}] start...", serviceExecuteDto);

        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setPropertyValues", requestRequestParams);

        log.info("Twin execute method setPropertyValues [Response={}] completed.", response);

        return response;
    }
    //**************************************************属性值相关====END***************************************************//

    //**************************************************关系相关====START***************************************************//
    @ApiOperation(value = "获取实体所有关联实体信息", notes = "获取实体所有关联实体信息")
    @PostMapping("/getRelationEntityCode")
    public APIResponse getRelationEntityCode(@RequestBody EntityServiceExecuteDto serviceExecuteDto) {
        log.info("Twin execute method getRelationEntityCode [RequestBody={}] start...", serviceExecuteDto);

        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "getRelationEntityCode", requestRequestParams);

        log.info("Twin execute method getRelationEntityCode [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "给当前实体设置关联实体", notes = "给当前实体设置关联实体")
    @PostMapping("/setRelationEntityCode")
    public APIResponse setRelationEntityCode(@RequestBody EntitySetRelationDto serviceExecuteDto) {
        log.info("Twin execute method setRelationEntityCode [RequestBody={}] start...", serviceExecuteDto);

        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setRelationEntityCode", requestRequestParams);

        log.info("Twin execute method setRelationEntityCode [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "根据关系编码删除实体关系", notes = "根据关系编码删除实体关系")
    @PostMapping("/removeRelationEntityCode")
    public APIResponse removeRelationEntityCode(@RequestBody EntityRelationDto serviceExecuteDto) {
        log.info("Twin execute method removeRelationEntityCode [RequestBody={}] start...", serviceExecuteDto);

        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "removeRelationEntityCode", requestRequestParams);

        log.info("Twin execute method removeRelationEntityCode [Response={}] completed.", response);

        return response;
    }
    //**************************************************关系相关====END***************************************************//
}
