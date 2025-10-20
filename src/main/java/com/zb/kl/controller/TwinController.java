package com.zb.kl.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.EntityRelationDto;
import com.zb.kl.kldtcommons.entity.dto.EntityServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetPropertyValuesDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetRelationDto;
import com.zb.kl.kldtppp.entity.dto.TSDBCommonQueryDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSingleAspectQueryDto;
import com.zb.kl.model.vo.EntityConfigVo;
import com.zb.kl.model.vo.EntityVo;
import com.zb.kl.service.TwinService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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
@Api(tags = "实体属性、关系操作")
public class TwinController {
    private final TwinService twinService;

    //**************************************************属性值相关====START***************************************************//
    @ApiOperation(value = "实体属性批量赋值", notes = "实体属性批量赋值")
    @PostMapping("/setPropertyValues")
    public APIResponse<Object> setPropertyValues(@RequestBody EntitySetPropertyValuesDto serviceExecuteDto) {
        log.info("Twin execute method setPropertyValues [RequestBody={}] start...", serviceExecuteDto);

        APIResponse<Object> response = twinService.setPropertyValues(serviceExecuteDto);

        log.info("Twin execute method setPropertyValues [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "获取实体某个面所有字段值", notes = "获取实体某个面所有字段值")
    @PostMapping("/getAspectValues")
    public APIResponse<Object> getAspectValues(@RequestBody EntitySetPropertyValuesDto serviceExecuteDto) {
        log.info("Twin execute method getAspectValues [RequestBody={}] start...", serviceExecuteDto);

        APIResponse<Object> response = twinService.getAspectValues(serviceExecuteDto);

        log.info("Twin execute method getAspectValues [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "获取实体所有属性值", notes = "获取实体所有属性值")
    @PostMapping("/getAllValues")
    public APIResponse<Object> getAllValues(@RequestBody EntityServiceExecuteDto serviceExecuteDto) {
        log.info("Twin execute method getAllValues [RequestBody={}] start...", serviceExecuteDto);

        APIResponse<Object> response = twinService.getAllValues(serviceExecuteDto);

        log.info("Twin execute method getAllValues [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "获取孪生体某个属性上,数字模型某些字段某个时间段内的历史值", notes = "获取孪生体某个属性上,数字模型某些字段某个时间段内的历史值")
    @PostMapping("/getAspectPropertiesValueHis")
    public APIResponse<Object> getAspectPropertiesValueHis(@RequestBody TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto) {
        log.info("Twin execute method getAspectPropertiesValueHis [RequestBody={}] start...", tsdbSingleAspectQueryDto);

        APIResponse<Object> response = twinService.getAspectPropertiesValueHis(tsdbSingleAspectQueryDto);

        log.info("Twin execute method getAspectPropertiesValueHis [Response={}] completed.", response);

        return response;
    }

    /**
     * @param tsdbCommonQueryDto
     * @return
     *      eg: {"code":0,"msg":"请求成功！","data":{"schema":[{"code":"timestamp","dataType":"LONG","name":"timestamp","description":"timestamp","ordinal":0},{"code":"super_power","dataType":"DATASET","name":"super_power","description":"AspectModel description","ordinal":0},{"code":"positive_energy","dataType":"DATASET","name":"positive_energy","description":"AspectModel description","ordinal":0}],"data":[{"super_power":{"schema":[{"code":"showName","dataType":"STRING","name":"showName","description":"AspectModel show name","ordinal":0},{"code":"name","dataType":"STRING","name":"name","description":"AspectModel name","ordinal":0},{"code":"description","dataType":"STRING","name":"description","description":"AspectModel description","ordinal":0},{"code":"id","dataType":"String","name":"id","description":"","ordinal":1},{"code":"arm","dataType":"VIDEO","name":"arm","description":"AspectModel description","ordinal":0},{"code":"age","dataType":"DOUBLE","name":"age","description":"AspectModel description","ordinal":0}],"data":[{"age":14.0}]},"timestamp":1727249221619}]}}
     */
    @ApiOperation(value = "获取孪生体所有属性,关联的数字模型所有字段某个时间段内的历史值", notes = "获取孪生体所有属性,关联的数字模型所有字段某个时间段内的历史值")
    @PostMapping("/getPropertiesValueHis")
    public APIResponse<Object> getPropertiesValueHis(@RequestBody TSDBCommonQueryDto tsdbCommonQueryDto) {
        log.info("Twin execute method getPropertiesValueHis [RequestBody={}] start...", tsdbCommonQueryDto);

        APIResponse<Object> response = twinService.getPropertiesValueHis(tsdbCommonQueryDto);

        log.info("Twin execute method getPropertiesValueHis [Response={}] completed.", response);

        return response;
    }
    //**************************************************属性值相关====END***************************************************//

    //**************************************************关系相关====START***************************************************//
    @ApiOperation(value = "获取实体所有关联实体信息", notes = "获取实体所有关联实体信息")
    @PostMapping("/getRelationEntityCode")
    public APIResponse<Object> getRelationEntityCode(@RequestBody EntityServiceExecuteDto serviceExecuteDto) {
        log.info("Twin execute method getRelationEntityCode [RequestBody={}] start...", serviceExecuteDto);
        if(serviceExecuteDto.getRecursive() == null){
            serviceExecuteDto.setRecursive(true);
        }
        APIResponse<Object> response = twinService.getRelationEntityCode(serviceExecuteDto);

        log.info("Twin execute method getRelationEntityCode [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "给当前实体设置关联实体", notes = "给当前实体设置关联实体")
    @PostMapping("/setRelationEntityCode")
    public APIResponse<Object> setRelationEntityCode(@RequestBody EntitySetRelationDto serviceExecuteDto) {
        log.info("Twin execute method setRelationEntityCode [RequestBody={}] start...", serviceExecuteDto);

        APIResponse<Object> response = twinService.setRelationEntityCode(serviceExecuteDto);

        log.info("Twin execute method setRelationEntityCode [Response={}] completed.", response);

        return response;
    }

    @ApiOperation(value = "根据关系编码删除实体关系", notes = "根据关系编码删除实体关系")
    @PostMapping("/removeRelationEntityCode")
    public APIResponse<Object> removeRelationEntityCode(@RequestBody EntityRelationDto serviceExecuteDto) {
        log.info("Twin execute method removeRelationEntityCode [RequestBody={}] start...", serviceExecuteDto);

        APIResponse<Object> response = twinService.removeRelationEntityCode(serviceExecuteDto);

        log.info("Twin execute method removeRelationEntityCode [Response={}] completed.", response);

        return response;
    }
    //**************************************************关系相关====END***************************************************//


    @ApiOperation(value = "保存实体配置", notes = "保存实体配置")
    @PostMapping("/setConfigurationData")
    public APIResponse<Object> setConfigurationData(@RequestBody EntityConfigVo vo){
        log.info("Twin execute method setConfigurationData [RequestBody={}] start...", vo);
        APIResponse<Object> response = twinService.setConfigurationData(vo);
        log.info("Twin execute method setConfigurationData [Response={}] completed.", response);
        return response;
    }

    @ApiOperation(value = "获取实体配置", notes = "获取实体配置")
    @GetMapping("/getConfigurationData")
    public APIResponse<Object> getConfigurationData(String abilityCode, String twinCode, String entityCode){
        log.info("Twin execute method getConfigurationData [abilityCode={}，twinCode={},entityCode={}] start...", abilityCode, twinCode, entityCode);
        APIResponse<Object> response = twinService.getConfigurationData(abilityCode, twinCode, entityCode);
        log.info("Twin execute method getConfigurationData [Response={}] completed.", response);
        return response;
    }

    @ApiOperation(value = "添加实体和属性", notes = "添加实体和属性")
    @PostMapping("/addEntityAndProperty")
    public APIResponse<Object> addEntityAndProperty(@RequestBody EntityVo entityVo){
        return twinService.addEntityAndProperty(entityVo);
    }

    @ApiOperation(value = "更新实体名称和属性", notes = "更新实体名称和属性")
    @PostMapping(value = "/updateEntityNameAndProperty")
    public Object updateEntityNameAndProperty(@RequestBody EntitySetPropertyValuesDto serviceExecuteDto){
        log.info("Twin execute method updateEntityNameAndProperty [RequestBody={}] start...", serviceExecuteDto);
        APIResponse<Object> response = twinService.updateEntityNameAndProperty(serviceExecuteDto);
        log.info("Twin execute method updateEntityNameAndProperty [Response={}] completed.", response);
        return response;
    }
}
