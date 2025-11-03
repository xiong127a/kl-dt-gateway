package com.zb.kl.controller;

import cn.hutool.core.collection.CollUtil;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.entity.dto.EntityAlias;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtppp.entity.dto.nebula.*;
import com.zb.kl.model.vo.LLMConfigurationVo;
import com.zb.kl.service.TwinEntityService;
import com.zb.kl.util.FileUtil;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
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

    @ApiOperation(value = "查询孪生体实体列表,不分页", notes = "查询孪生体实体列表,不分页")
    @GetMapping(value = "/getDigitalTwinEntityList")
    public Object getDigitalTwinEntityList(TwinEntityQuery twinEntityQuery) {
        try {
            log.info("getDigitalTwinEntityList twinEntityQuery : [{}]", objectMapper.writeValueAsString(twinEntityQuery));

            Object result = entityService.getDigitalTwinEntityList(twinEntityQuery);

            log.info("getDigitalTwinEntityList result [{}]", objectMapper.writeValueAsString(result));

            return result;
        } catch (Exception e) {
            log.error("getDigitalTwinEntityList error.", e);

            return Response.failure(String.format("getDigitalTwinEntityList error. Error reason is [%s]", e.getMessage()));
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

    @ApiImplicitParam(name = "entityCode", value = "实体code", example = "ENTITY_test")
    @ApiOperation(value = "根据实体id删除实体", notes = "根据实体code删除实体")
    @PostMapping(value = "/deleteEntityByCode")
    public Object deleteEntityByCode(@RequestBody List<String> entityCodeList) {
        try {
            log.info("Twin entity deleteEntityByCode entityCodeList : [{}]", JSON.toJSON(entityCodeList));

            Object result = entityService.deleteEntityByCode(entityCodeList);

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

    @ApiOperation(value = "上传图片", notes = "上传图片")
    @PostMapping("/upload/{id}")
    public Object filesUpload(@PathVariable("id") String id,
                              @RequestBody MultipartFile multipartFile) throws Exception {
        if (multipartFile == null || multipartFile.isEmpty() || StringUtils.isEmpty(id)) {
            return APIResponse.failure(7, "filesUpload 参数为null");
        }
        String fileName = multipartFile.getOriginalFilename();
        File file = FileUtil.multiToFile(multipartFile);
        return entityService.filesUpload(id, fileName, file);
    }

    @ApiOperation(value = "上级组织", notes = "根据领域code和孪生体code获取实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "领域code", dataType = "String", required = true),
    })
    @GetMapping(value = "/getTwinEntityVoList")
    public Object getTwinEntityVoList(@RequestParam("twinCode") String twinCode, @RequestParam("abilityCode") String abilityCode) throws JsonProcessingException {
        if (StringUtils.isEmpty(abilityCode) || StringUtils.isEmpty(twinCode)) {
            return APIResponse.failure(7, "getTwinEntityVoList 参数为null");
        }
        Object result = entityService.getTwinEntityVoList(twinCode, abilityCode);
        log.info("Twin entity getTwinEntityVoList result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "组织树", notes = "根据领域code和孪生体code获取实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "领域code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "queryParam", value = "查询参数", dataType = "String"),
    })
    @GetMapping(value = "/organizationTree")
    public Object organizationTree(String abilityCode, String queryParam) throws JsonProcessingException {
        if (StringUtils.isEmpty(abilityCode)) {
            return Response.failure(7, "organizationTree 参数为null");
        }
        Object result = entityService.organizationTree(abilityCode, queryParam);
        log.info("Twin entity organizationTree result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "组织删除", notes = "根据组织id删除组织")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "领域code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "id", value = "组织id", dataType = "String", required = true),
    })
    @GetMapping(value = "/deleteOrganization")
    public Object deleteOrganization(String abilityCode, String id) throws JsonProcessingException {
        Object result = entityService.deleteOrganization(abilityCode, id);
        log.info("Twin entity deleteOrganization result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "实体详情", notes = "实体详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "id", value = "实体id", dataType = "String", required = true)
    })
    @GetMapping(value = "/getEntityDetails")
    public Object getEntityDetails(String id) throws JsonProcessingException {
        Object result = entityService.entityDetails(id);
        log.info("Twin entity getEntityDetails result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "根据实体code查询实体详情", notes = "根据实体code查询实体详情")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "code", value = "实体code", dataType = "String", required = true)
    })
    @GetMapping(value = "/entityDetailsByCode")
    public Object entityDetailsByCode(String code) throws JsonProcessingException {
        Object result = entityService.entityDetailsByCode(code);
        log.info("Twin entity entityDetailsByCode result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "所属孪生体", notes = "获取元素实体下的所有孪生体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value= "能力code", dataType = "STRING", required = true)
    })
    @GetMapping(value = "/getAllElementTwin")
    public Object getAllElementTwin(String abilityCode) throws JsonProcessingException {
        Object result = entityService.getAllElementTwin(abilityCode);
        log.info("Twin entity getAllElementTwin result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "实体数量", notes = "根据能力code查询实体数量")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true)
    })
    @GetMapping(value = "/countEntityByAbilityCode")
    public Object countEntityByAbilityCode(String abilityCode) {
        return entityService.countEntityByAbilityCode(abilityCode);
    }

    @ApiOperation(value = "根据孪生体code获取对应的实体", notes = "根据孪生体code获取对应的实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCodes", value = "孪生体code列表", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityType", value = "实体类型", dataType = "String", required = true)
    })
    @GetMapping(value = "/getEntityByTwinCodes")
    public Object getEntityByTwinCodes(String twinCodes, Integer entityType) throws JsonProcessingException {
        Object result = entityService.getEntityByTwinCodes(twinCodes, entityType);
        log.info("Twin entity getEntityByTwinCodes result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "获取领域下的所有实体", notes = "包括组织实体和元素实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true)
    })
    @GetMapping(value = "/getAbilityAllEntity")
    public Object getAbilityAllEntity(String abilityCode) throws JsonProcessingException {
        Object result = entityService.getAbilityAllEntity(abilityCode);
        log.info("Twin entity getAbilityAllEntity result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "获取领域下除去当前、关联后的所有元素实体", notes = "获取领域下除去当前、关联后的所有元素实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "currentTwinCode", value = "当前孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "currentEntityCode", value = "当前实体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityName", value = "查询实体名称，模糊搜索", dataType = "String")
    })
    @GetMapping(value = "/queryOtherEntities")
    public Object queryOtherEntities(String abilityCode, String currentTwinCode, String currentEntityCode, String entityName) {
        log.info("Twin entity queryOtherEntities start ... [abilityCode={}] [currentTwinCode={}] [currentEntityCode={}] [entityName={}]",
                abilityCode, currentTwinCode, currentEntityCode, entityName);

        return entityService.queryOtherEntities(abilityCode, currentTwinCode, currentEntityCode, entityName);
    }

    @ApiOperation(value = "保存实体别名", notes = "保存实体别名")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "entityAlias", value = "别名列表", dataType = "json", required = true)
    })
    @PostMapping(value = "/saveEntityAlias")
    public Object saveEntityAlias(@RequestBody EntityAlias entityAlias) throws JsonProcessingException {
        Object result = entityService.saveEntityAlias(entityAlias);
        log.info("Twin entity saveEntityAlias result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "获取组织节点下所有元素数据（包括了当前节点下所有子节点）", notes = "获取组织节点下所有元素数据（包括了当前节点下所有子节点）")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "organizationId", value = "组织id", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "pageNo", value = "当前页数", dataType = "Long", required = true),
            @ApiImplicitParam(paramType = "query", name = "pageSize", value = "每页条数", dataType = "Long", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityNameParam", value = "查询条件，实体名称", dataType = "String")
    })
    @GetMapping(value = "/getEntityByOrganization")
    public Object getEntityByOrganization(String abilityCode, String organizationId, Long pageNo, Long pageSize, String entityNameParam) throws JsonProcessingException {
        log.info("getEntityByOrganization abilityCode={}, organizationId={}, pageNo={}, pageSize={}, entityNameParam={}", abilityCode, organizationId, pageNo, pageSize, entityNameParam);
        Object result = entityService.getEntityByOrganization(abilityCode, organizationId, pageNo, pageSize, entityNameParam);
        log.info("Twin entity getEntityByOrganization result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }


    @ApiOperation(value = "管理中心实体添加到能力中心",notes = "管理中心实体添加到能力中心")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "organizationIds", value = "组织id，多个以逗号分割", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityIds", value = "管理中心实体id,多个以逗号分割", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityType", value = "实体类型，1：组织实体，2：元素实体", dataType = "int", required = true),
            @ApiImplicitParam(paramType = "query", name = "relationCode", value = "关系Code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "relationName", value = "关系名称", dataType = "String", required = true),
    })
    @GetMapping(value = "/manageCenterAddEntity")
    public Object manageCenterAddEntity(String abilityCode, String organizationIds, String entityIds, int entityType, String relationCode, String relationName) throws JsonProcessingException {
        Object result = entityService.manageCenterAddEntity(abilityCode, organizationIds, entityIds, entityType, relationCode, relationName);
        log.info("Twin entity manageCenterAddEntity result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "管理中心实体添加到能力中心",notes = "管理中心实体添加到能力中心")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityId", value = "管理中心实体id", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityType", value = "实体类型，1：组织实体，2：元素实体", dataType = "Integer", required = true),
            @ApiImplicitParam(paramType = "query", name = "organizationIds", value = "组织id，多个以逗号分割", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "alias", value = "别名，多个以逗号分割", dataType = "String", required = true)
    })
    @GetMapping(value = "/updateManageCenterEntity")
    public Object updateManageCenterEntity(String abilityCode, String entityId, Integer entityType, String organizationIds, String alias) throws JsonProcessingException {
        Object result = entityService.updateManageCenterEntity(abilityCode, entityId, entityType, organizationIds, alias);
        log.info("Twin entity updateManageCenterEntity result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "删除管理中心实体",notes = "从能力中心删除管理中心实体")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "abilityCode", value = "能力code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "entityId", value = "组织id", dataType = "String", required = true)
    })
    @GetMapping(value = "/removeManageCenterEntity")
    public Object removeManageCenterEntity(String abilityCode, String entityId) throws JsonProcessingException {
        Object result = entityService.removeManageCenterEntity(abilityCode, entityId);
        log.info("Twin entity removeManageCenterEntity result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "删除数据表", notes = "删除数据表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "propCodes", value = "属性code，多个以逗号分割", dataType = "String", required = true)
    })
    @GetMapping(value = "/deleteDataTable")
    public Object deleteDataTable(String twinCode, String propCodes) throws JsonProcessingException {
        Object result = entityService.deleteDataTable(twinCode, propCodes);
        log.info("Twin deleteDataTable result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }


    @ApiOperation(value = "获取用户会话列表", notes = "获取用户会话列表")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "userId", value = "用户id", dataType = "String", required = true)
    })
    @GetMapping(value = "/getLLMChatList")
    public Object getLLMChatList(String userId, String entityCode, Long pageNo, Long pageSize) throws JsonProcessingException {
        Object result = entityService.getLLMChatList(userId, entityCode, pageNo, pageSize);
        log.info("Twin getLLMChatList result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "通过sessionid查询大模型会话历史数据", notes = "通过sessionid查询大模型会话历史数据")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "sessionId", value = "sessionId", dataType = "String", required = true)
    })
    @GetMapping(value = "/getLlmChatHistory")
    public Object getLlmChatHistory(String sessionId) throws JsonProcessingException {
        Object result = entityService.getLlmChatHistory(sessionId);
        log.info("Twin getLlmChatHistory result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "根据id删除会话", notes = "根据id删除会话")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "id", value = "会话id", dataType = "String", required = true)
    })
    @GetMapping(value = "/deleteLLMChat")
    public Object deleteLLMChat(String id) throws JsonProcessingException {
        Object result = entityService.deleteLLMChat(id);
        log.info("Twin deleteLLMChat result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "更新会话信息", notes = "更新会话信息")
    @PostMapping(value = "/updateLLMChat")
    public Object updateLLMChat(@RequestBody LLMChat llmChat) throws JsonProcessingException {
        Object result = entityService.updateLLMChat(llmChat);
        log.info("Twin updateLLMChat result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "查询孪生体实体列表-新", notes = "查询孪生体实体列表-新")
    @GetMapping(value = "/getDigitalTwinEntity")
    public Object getDigitalTwinEntity(TwinEntityQuery twinEntityQuery) throws JsonProcessingException {
        Object result = entityService.getDigitalTwinEntity(twinEntityQuery);
        log.info("Twin getDigitalTwinEntity result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "查询实体重名", notes = "查询实体重名")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "entityName", value = "实体名称", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "userId", value = "用户id", dataType = "String", required = true),
            @ApiImplicitParam(paramType = "query", name = "twinCode", value = "孪生体code", dataType = "String")
    })
    @GetMapping(value = "/doubleNameCheck")
    public Object doubleNameCheck(String entityName, String userId, String twinCode) throws JsonProcessingException {
        if (StringUtils.isBlank(entityName)) {
            return Response.failure("实体名称不能为空");
        }
        if (StringUtils.isBlank(userId)) {
            return Response.failure("用户id不能为空");
        }
        Object result = entityService.doubleNameCheck(entityName, userId, twinCode);
        log.info("Twin doubleNameCheck result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "更新LLM配置", notes = "更新LLM配置")
    @PostMapping(value = "/updateLLMConfiguration")
    public Object updateLLMConfiguration(@RequestBody LLMConfigurationVo vo) throws JsonProcessingException {
        Object result = entityService.updateLLMConfiguration(vo);
        log.info("Twin updateLLMConfiguration result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "关系属性添加到知识图谱中", notes = "关系属性添加到知识图谱中")
    @PostMapping(value = "/addKnowledgeGraphEdgeColumns")
    public Object addKnowledgeGraphEdgeColumns(@RequestBody KnowledgeGraphEdgeColumnsDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getGraphEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.addKnowledgeGraphEdgeColumns(request);
        log.info("Twin addKnowledgeGraphEdgeColumns result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }


    @ApiOperation(value = "删除关系属性", notes = "删除关系属性")
    @PostMapping(value = "/deleteKnowledgeGraphEdgeColumns")
    public Object deleteKnowledgeGraphEdgeColumns(@RequestBody KnowledgeGraphEdgeColumnsDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getGraphEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.deleteKnowledgeGraphEdgeColumns(request);
        log.info("Twin deleteKnowledgeGraphEdgeColumns result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "插入关系数据", notes = "插入关系数据")
    @PostMapping(value = "/insertKnowledgeGraphEdgeData")
    public Object insertKnowledgeGraphEdgeData(@RequestBody KnowledgeGraphEdgeDataInsertDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getGraphEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.insertKnowledgeGraphEdgeData(request);
        log.info("Twin insertKnowledgeGraphEdgeData result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "删除关系数据", notes = "删除关系数据")
    @PostMapping(value = "/deleteKnowledgeGraphEdgeData")
    public Object deleteKnowledgeGraphEdgeData(@RequestBody KnowledgeGraphEdgeDataDeleteDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getGraphEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.deleteKnowledgeGraphEdgeData(request);
        log.info("Twin deleteKnowledgeGraphEdgeData result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "批量删除关系数据", notes = "批量删除关系数据")
    @PostMapping(value = "/deleteKnowledgeGraphEdgeDataBatch")
    public Object deleteKnowledgeGraphEdgeDataBatch(@RequestBody List<KnowledgeGraphEdgeDataDeleteDto> relationList) throws JsonProcessingException {
        log.info("deleteKnowledgeGraphEdgeDataBatch入参={}", JSON.toJSON(relationList));
        for (KnowledgeGraphEdgeDataDeleteDto knowledgeGraphEdgeDataDeleteDto : relationList) {
            this.deleteKnowledgeGraphEdgeData(knowledgeGraphEdgeDataDeleteDto);
        }
        return Response.success("批量删除成功");
    }

    @ApiOperation(value = "关系和属性管理-编辑回显", notes = "关系和属性管理-编辑回显")
    @PostMapping(value = "/getKnowledgeGraphEdgeColumns")
    public Object getKnowledgeGraphEdgeColumns(@RequestBody KnowledgeGraphEdgeCreateDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getOrganizationEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.getKnowledgeGraphEdgeColumns(request);
        log.info("Twin getKnowledgeGraphEdgeColumns result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "查询关系属性定义", notes = "查询关系属性定义")
    @PostMapping(value = "/getRelationProperties")
    public Object getRelationProperties(@RequestBody KnowledgeGraphEdgeCreateDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getOrganizationEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.getRelationProperties(request);
        log.info("Twin getRelationProperties result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @ApiOperation(value = "实体关系管理-分页列表", notes = "实体关系管理-分页列表")
    @PostMapping(value = "/getKnowledgeGraphEdgeData")
    public Object getKnowledgeGraphEdgeData(@RequestBody KnowledgeGraphEdgeDataQueryDto request) throws JsonProcessingException {
        if(StrUtil.isEmpty(request.getGraphEntityCode())){
            return Response.failure("图实体code不能为空");
        }
        Object result = entityService.getKnowledgeGraphEdgeData(request);
        log.info("Twin getKnowledgeGraphEdgeData result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }


    @Operation(summary = "查询实体属性列表", description = "查询实体属性列表",
            parameters = {
                    @Parameter(name = "twinCode", description = "孪生体code", required = true),
                    @Parameter(name = "pageNo", description = "当前页数", required = true),
                    @Parameter(name = "pageSize", description = "每页显示条数", required = true)
            })
    @GetMapping(value = "/getTwinEntityProperty")
    public Object getTwinEntityProperty(TwinEntityQuery twinEntityQuery) {
        try {
            log.info("Twin entity getTwinEntityProperty twinEntityQuery : [{}]", objectMapper.writeValueAsString(twinEntityQuery));

            Object result = entityService.getTwinEntityProperty(twinEntityQuery);

            log.info("Twin entity getTwinEntityProperty result [{}]", objectMapper.writeValueAsString(result));

            return result;
        } catch (Exception e) {
            log.error("Page twin entity error.", e);

            return Response.failure(String.format("Page twin entity error. Error reason is [%s]", e.getMessage()));
        }
    }

    @Operation(summary = "查询实体属性列表", description = "查询实体属性列表",
            parameters = {
                    @Parameter(name = "twinCode", description = "孪生体code", required = true),
                    @Parameter(name = "pageNo", description = "当前页数", required = true),
                    @Parameter(name = "pageSize", description = "每页显示条数", required = true)
            })
    @GetMapping(value = "/entityPropertyDetails")
    public Object entityPropertyDetails(String entityId, String propertyCode) throws JsonProcessingException {
        Object result = entityService.entityPropertyDetails(entityId, propertyCode);
        log.info("Twin entityPropertyDetails result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "实体名称模糊查询", description = "实体名称模糊查询",
            parameters = {
                    @Parameter(name = "entityName", description = "实体名称", required = true),
                    @Parameter(name = "pageNo", description = "当前页数", required = true),
                    @Parameter(name = "pageSize", description = "每页显示条数", required = true)
            })
    @GetMapping(value = "/dimEntityName")
    public Object dimEntityName(String entityName, Long pageNo, Long pageSize) throws JsonProcessingException {
        Object result = entityService.dimEntityName(entityName, pageNo, pageSize);
        log.info("Twin dimEntityName result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "溯源列表", description = "通过taskId查询溯源列表",
            parameters = {
                    @Parameter(name = "taskId", description = "任务id", required = true, example = "")
            })
    @GetMapping(value = "/knowledgeTraceability")
    public Object knowledgeTraceability(String taskId) throws JsonProcessingException {
        Object result = entityService.knowledgeTraceability(taskId);
        log.info("Twin KnowledgeTraceability result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "相似度检测分页", description = "相似度检测分页",
            parameters = {
                    @Parameter(name = "twinCode", description = "本体code", required = true, example = ""),
                    @Parameter(name = "entityName ", description = "实体code", required = true, example = ""),
                    @Parameter(name = "pageNo", description = "当前页数", required = true, example = ""),
                    @Parameter(name = "pageSize", description = "每页条数", required = true, example = "")
            })
    @GetMapping(value = "/similarityPage")
    public Object similarityPage(String twinCode, String entityName, Long pageNo, Long pageSize) throws JsonProcessingException {
        log.info("similarityPage twinCode={}, entityName={}, pageNo={}, pageSize={}", twinCode, entityName, pageNo, pageSize);
        Object result = entityService.similarityPage(twinCode, entityName, pageNo, pageSize);
        log.info("Twin entity similarityPage result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "删除相似度检测结果", description = "删除相似度检测结果",
            parameters = {
                    @Parameter(name = "id", description = "数据id", required = true, example = "")
            })
    @GetMapping(value = "/similarityDeleteById")
    public Object similarityDeleteById(String id) throws JsonProcessingException {
        log.info("similarityDeleteById id={}", id);
        Object result = entityService.similarityDeleteById(id);
        log.info("Twin entity similarityDeleteById result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "相似度检测详情分页", description = "相似度检测详情分页",
            parameters = {
                    @Parameter(name = "id", description = "数据id", required = true, example = ""),
                    @Parameter(name = "pageNo", description = "当前页数", required = true, example = ""),
                    @Parameter(name = "pageSize", description = "每页条数", required = true, example = "")
            })
    @GetMapping(value = "/similarityDetailsPage")
    public Object similarityDetailsPage(String id, Long pageNo, Long pageSize) throws JsonProcessingException {
        log.info("similarityDetailsPage id={}, pageNo={}, pageSize={}", id, pageNo, pageSize);
        Object result = entityService.similarityDetailsPage(id, pageNo, pageSize);
        log.info("Twin entity similarityDetailsPage result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "相似度检测详情", description = "相似度检测详情",
            parameters = {
                    @Parameter(name = "id", description = "数据id", required = true, example = "")
            })
    @GetMapping(value = "/similarityDetails")
    public Object similarityDetails(String id) throws JsonProcessingException {
        log.info("similarityDetails id={}", id);
        Object result = entityService.similarityDetails(id);
        log.info("Twin entity similarityDetails result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "获取相似度检测详情下拉框", description = "获取相似度检测详情下拉框",
            parameters = {
                    @Parameter(name = "id", description = "数据id", required = true, example = "")
            })
    @GetMapping(value = "/similarityComboBox")
    public Object similarityComboBox(String id) throws JsonProcessingException {
        log.info("similarityComboBox id={}", id);
        Object result = entityService.similarityComboBox(id);
        log.info("Twin entity similarityComboBox result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "忽略实体融合", description = "忽略实体融合",
            parameters = {
                    @Parameter(name = "id", description = "数据id", required = true, example = ""),
                    @Parameter(name = "entityId", description = "实体id", required = true, example = "")
            })
    @GetMapping(value = "/entityBlendIgnore")
    public Object entityBlendIgnore(String id, String entityId) throws JsonProcessingException {
        log.info("entityBlendIgnore id={} entityId={}", id, entityId);
        Object result = entityService.entityBlendIgnore(id, entityId);
        log.info("Twin entity entityBlendIgnore result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }

    @Operation(summary = "合并", description = "合并",
            parameters = {
                    @Parameter(name = "entityCode", description = "实体code", required = true, example = "")
            })
    @GetMapping(value = "/merge")
    public Object merge(String entityCode) throws JsonProcessingException {
        log.info("merge entityCode={}", entityCode);
        Object result = entityService.merge(entityCode);
        log.info("Twin entity merge result [{}]", objectMapper.writeValueAsString(result));
        return result;
    }
}
