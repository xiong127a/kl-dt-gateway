package com.zb.kl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.HashUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.controller.UserController;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.dto.EntityRelationDto;
import com.zb.kl.kldtcommons.entity.dto.EntityServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetPropertyValuesDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetRelationDto;
import com.zb.kl.kldtppp.entity.dto.TSDBCommonQueryDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSingleAspectQueryDto;
import com.zb.kl.kldtppp.entity.dto.nebula.KnowledgeGraphEdgeDataDeleteDto;
import com.zb.kl.model.entity.NodeView;
import com.zb.kl.model.vo.EntityConfigVo;
import com.zb.kl.model.vo.EntityVo;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.TwinEntityService;
import com.zb.kl.service.TwinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @date 2024/9/11 15:00
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@RequiredArgsConstructor
@Service
public class TwinServiceImpl implements TwinService {

    @Value("${magic.system-prompt}")
    private String magicSystemPrompt;
    @Value("${magic.next-step-prompt}")
    private String magicNextStepPrompt;
    @Value("${magic.vllm-datasource}")
    private String magicVLLMDatasource;
    @Value("${magic.maxSteps}")
    private Integer magicMaxSteps;

    @Value("${planMagic.system-prompt}")
    private String planMagicSystemPrompt;
    @Value("${planMagic.next-step-prompt}")
    private String planMagicNextStepPrompt;
    @Value("${planMagic.vllm-datasource}")
    private String planMagicVLLMDatasource;
    @Value("${planMagic.maxSteps}")
    private Integer planMagicMaxSteps;

    @Value("${KnowledgeGraph.abilityCode}")
    private String KnowledgeGraphAbilityCode;
    @Value("${KnowledgeGraph.OrganizationId}")
    private String KnowledgeGraphOrganizationId;
    @Value("${KnowledgeGraph.PropertyCode}")
    private String fixedPropertyCode;

    private final GatewayService gatewayService;

    private final ObjectMapper objectMapper;

    private final TwinEntityService entityService;

    private static final List<String> properties = Lists.newArrayList("code", "name", "description", "parentName");

    @Override
    public APIResponse<Object> getAllValues(EntityServiceExecuteDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse<Object> response = (APIResponse<Object>) gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "getAllValues", requestRequestParams);

        if (response.getData() != null) {
            //Engine response data.
            Map<String, Object> responseData;
            try {
                responseData = objectMapper.readValue(Convert.toStr(response.getData()), new TypeReference<>() {
                });
            } catch (JsonProcessingException e) {
                log.error("Response[{}].", response);

                throw new RuntimeException(e);
            }

            //Engine response list of data.
            List<Map<String, Object>> list = objectMapper.convertValue(responseData.get("data"), new TypeReference<>() {
            });
            if (CollUtil.isNotEmpty(list)) {
                Map<String, Object> values = list.get(0);

                for (Map.Entry<String, Object> propertyEntry : values.entrySet()) {
                    if (properties.contains(propertyEntry.getKey())) {
                        continue;
                    }

                    Map<String, Object> formatData;
                    try {
                        formatData = objectMapper.readValue(Convert.toStr(propertyEntry.getValue()), new TypeReference<>() {
                        });
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }

                    Object dataObj = formatData.get("data");
                    if (null != dataObj) {
                        List<Map<String, Object>> dataMaps = objectMapper.convertValue(dataObj, new TypeReference<>() {
                        });

                        boolean flag = false;
                        if (CollUtil.isNotEmpty(dataMaps)) {

                            for (Map.Entry<String, Object> dataEntry : dataMaps.get(0).entrySet()) {
                                Object dataValueObj = dataEntry.getValue();
                                Map<String, Object> formatDataMap;
                                try {
                                    formatDataMap = objectMapper.readValue(Convert.toStr(dataValueObj), new TypeReference<>() {
                                    });
                                } catch (JsonProcessingException e) {
                                    log.warn("It's no map, Ignore it.");

                                    continue;
                                }

                                //Handle fileName minFileUrl minFileName
                                dataEntry.setValue(formatDataMap);
                                flag = true;
                            }

                        }

                        if (flag) {
                            formatData.put("data", dataMaps);
                        }
                    }

                    propertyEntry.setValue(formatData);
                }

                ((Map) response.getData()).put("data", list);
            }

        }

        return response;
    }

    @Override
    public APIResponse<Object> getRelationEntityCode(EntityServiceExecuteDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse<Object> response = (APIResponse<Object>) gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "getRelationEntityCode", requestRequestParams);

        NodeView nodeView = NodeView.builder()
                .entityCode(serviceExecuteDto.getEntityCode())
                .build();

        if (response.getData() != null) {
            //Engine response data.
            Map<String, Object> responseData;
            try {
                responseData = objectMapper.readValue(Convert.toStr(response.getData()), new TypeReference<>() {
                });
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

            //Engine response list of data.
            List<Map<String, Object>> list = objectMapper.convertValue(responseData.get("data"), new TypeReference<>() {
            });

            if (CollUtil.isNotEmpty(list)) {

                List<NodeView.EntityNode> children = Lists.newArrayList();
                for (Map<String, Object> relationEntityMap : list) {

                    List<Map<String, String>> relationEntities;
                    try {
                        relationEntities = objectMapper.readValue(String.valueOf(relationEntityMap.get("relationEntities")), new TypeReference<>() {
                        });
                    } catch (JsonProcessingException e) {
                        log.error("Deserialization error", e);

                        throw new RuntimeException(e);
                    }

                    for (Map<String, String> relationEntity : relationEntities) {
//                        if(StrUtil.isNotEmpty(serviceExecuteDto.getParams()) &&
//                                serviceExecuteDto.getType() != null &&
//                                serviceExecuteDto.getType() == 2 &&
//                                serviceExecuteDto.getParams().equals(relationEntity.get("relationEntityCode"))){
//                            continue;
//                        }
                        children.add(NodeView.EntityNode.builder()
                                .relationCode(Convert.toStr(relationEntityMap.get("relationCode")))
                                .relationName(Convert.toStr(relationEntityMap.get("relationName")))
                                .entityId(Convert.toStr(relationEntity.get("relationEntityId"), ""))
                                .entityCode(relationEntity.get("relationEntityCode"))
                                .entityName(relationEntity.get("relationEntityName"))
                                .relationTwinId(Convert.toStr(relationEntity.get("relationTwinId"), ""))
                                .relationTwinCode(Convert.toStr(relationEntity.get("relationTwinCode"), ""))
                                .isNextStep(Convert.toBool(relationEntityMap.get("isNextStep"), false))
                                .build());
                    }

//                    if(serviceExecuteDto.getType() != null && serviceExecuteDto.getType() == 2 &&
                    //TODO 先注释
                    /*if(Constant.ORGANIZATION.equals(serviceExecuteDto.getTwinCode())){
                        children.add(NodeView.EntityNode.builder()
                                .relationTwinId(Convert.toStr(relationEntityMap.get("twinId")))
                                .relationCode(Convert.toStr(relationEntityMap.get("relationCode")))
                                .relationName(Convert.toStr(relationEntityMap.get("relationName")))
                                .entityCode(Convert.toStr(relationEntityMap.get("entityCode")))
                                .entityName(Convert.toStr(relationEntityMap.get("entityName")))
                                .build());
                    }*/
                }

                nodeView.setChildren(children);
            }
        }

        return APIResponse.success(nodeView);
    }

    @Override
    public APIResponse<Object> setPropertyValues(EntitySetPropertyValuesDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return (APIResponse<Object>) gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setPropertyValues", requestRequestParams);
    }

    @Override
    public APIResponse<Object> setRelationEntityCode(EntitySetRelationDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return (APIResponse<Object>) gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setRelationEntityCode", requestRequestParams);
    }

    @Override
    public APIResponse<Object> removeRelationEntityCode(EntityRelationDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return (APIResponse<Object>) gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "removeRelationEntityCode", requestRequestParams);
    }

    @Override
    public APIResponse<Object> getAspectPropertiesValueHis(TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(tsdbSingleAspectQueryDto, Map.class);

        return (APIResponse<Object>) gatewayService.executeTwinBody(tsdbSingleAspectQueryDto.getAbilityCode(), tsdbSingleAspectQueryDto.getTwinCode(),
                tsdbSingleAspectQueryDto.getEntityCode(), "getAspectPropertiesValueHis", requestRequestParams);
    }

    @Override
    public APIResponse<Object> getPropertiesValueHis(TSDBCommonQueryDto tsdbCommonQueryDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(tsdbCommonQueryDto, Map.class);

        APIResponse<Object> response = (APIResponse<Object>) gatewayService.executeTwinBody(tsdbCommonQueryDto.getAbilityCode(), tsdbCommonQueryDto.getTwinCode(),
                tsdbCommonQueryDto.getEntityCode(), "getPropertiesValueHis", requestRequestParams);

        if (response.getCode().equals(0)) {
            Object responseData = response.getData();
            Map<String, Object> responseDataMap;
            try {
                responseDataMap = objectMapper.readValue(String.valueOf(responseData), new TypeReference<>() {
                });
            } catch (JsonProcessingException e) {
                log.error("Parse engine response msg error", e);

                throw new RuntimeException(e);
            }

            if (responseDataMap.containsKey("data")) {
                Object dataObj = responseDataMap.get("data");

                List<Map<String, Object>> innerDataMaps = objectMapper.convertValue(dataObj, new TypeReference<>() {
                });
                for (Map<String, Object> innerDataMap : innerDataMaps) {

                    for (Map.Entry<String, Object> propCodeDataEntry : innerDataMap.entrySet()) {

                        /* super_power */
                        String propCode = propCodeDataEntry.getKey();
                        /* "{\"schema\":[{\"code\":\"showName\",\"dataType\":\"STRING\",\"name\":\"showName\",\"description\":\"AspectModel show name\",\"ordinal\":0},{\"code\":\"name\",\"dataType\":\"STRING\",\"name\":\"name\",\"description\":\"AspectModel name\",\"ordinal\":0},{\"code\":\"description\",\"dataType\":\"STRING\",\"name\":\"description\",\"description\":\"AspectModel description\",\"ordinal\":0},{\"code\":\"id\",\"dataType\":\"String\",\"name\":\"id\",\"description\":\"\",\"ordinal\":1},{\"code\":\"arm\",\"dataType\":\"VIDEO\",\"name\":\"arm\",\"description\":\"AspectModel description\",\"ordinal\":0},{\"code\":\"age\",\"dataType\":\"DOUBLE\",\"name\":\"age\",\"description\":\"AspectModel description\",\"ordinal\":0}],\"data\":[{\"age\":14.0}]}" */
                        Object propDataObj = propCodeDataEntry.getValue();

                        if (!"timestamp".equals(propCode)) {
                            try {
                                Map<String, Object> propDataMap = objectMapper.readValue(String.valueOf(propDataObj), new TypeReference<>() {
                                });

                                propCodeDataEntry.setValue(propDataMap);
                            } catch (JsonProcessingException e) {
                                log.error("Parse propData[PropData={}] error", propDataObj);

                                throw new RuntimeException(e);
                            }
                        }
                    }

                }

                responseDataMap.put("data", innerDataMaps);
                response.setData(responseDataMap);
            }
        }

        return response;
    }

    @Override
    public APIResponse<Object> getAspectValues(EntitySetPropertyValuesDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return (APIResponse<Object>) gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "getAspectValues", requestRequestParams);
    }

    @Override
    public APIResponse<Object> setConfigurationData(EntityConfigVo vo) {
        JSONObject jsonObject;
        if (vo.getConfigs() == null || vo.getConfigs().isEmpty()) {
            jsonObject = new JSONObject();
            setPrompt(jsonObject, vo);
            setReact(jsonObject, vo);
            setDatasource(jsonObject, vo);
        } else {
            jsonObject = new JSONObject(vo.getConfigs());
            if (!jsonObject.has("prompt")) {
                setPrompt(jsonObject, vo);
            }
            if (!jsonObject.has("datasource")) {
                setDatasource(jsonObject, vo);
            }
            if (!jsonObject.has("reAct")){
                setReact(jsonObject, vo);
            }
        }
        if (vo.getConfigType() != null && StrUtil.isNotEmpty(vo.getConfigs())) {
            JSONObject resultJson = new JSONObject();
            APIResponse response = getConfigurationData(vo.getAbilityCode(), vo.getTwinCode(), vo.getEntityCode());
            if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
                if (response.getData() != null) {
                    JSONObject twinResultJsonObj = new JSONObject(response.getData().toString());
                    if (twinResultJsonObj.has("data")) {
                        if (!twinResultJsonObj.getJSONArray("data").isEmpty()) {
                            String result = twinResultJsonObj.getJSONArray("data").getJSONObject(0).getString("result");
                            JSONArray array = new JSONArray(result);
                            for (int i = 0; i < array.length(); i++) {
                                // dataSet
                                JSONObject obj = array.getJSONObject(i);
                                JSONArray dataArray = obj.getJSONArray("data");
                                resultJson.put(obj.getString("code"), dataArray);
                            }
                        }
                    }
                }
            }
            JSONObject configJson = new JSONObject(vo.getConfigs());
            if (vo.getConfigType() == 1) {
                JSONArray toolArray = new JSONArray();
                toolArray.put(configJson);
                resultJson.put("toolList", toolArray);
            } else if (vo.getConfigType() == 2) {
                resultJson.put("prompt", configJson.getJSONArray("prompt"));
                resultJson.put("reAct", configJson.getJSONArray("reAct"));
                resultJson.put("datasource", configJson.getJSONArray("datasource"));
            }
            jsonObject = resultJson;
        }

        Map<String, Object> params = new HashMap<>();
        params.put("configs", jsonObject.toString());
        return (APIResponse<Object>) gatewayService.executeTwinBody(vo.getAbilityCode(), vo.getTwinCode(),
                vo.getEntityCode(), "setConfigurationData", params);
    }

    @Override
    public APIResponse<Object> getConfigurationData(String abilityCode, String twinCode, String entityCode) {
        return (APIResponse<Object>) gatewayService.executeTwinBody(abilityCode, twinCode,
                entityCode, "getConfigurationData", new HashMap<>());
    }

    @Override
    public APIResponse<Object> addEntityAndProperty(EntityVo entityVo){
        if(StrUtil.isEmpty(entityVo.getAbilityCode())){
            entityVo.setAbilityCode(KnowledgeGraphAbilityCode);
        }
        if(StrUtil.isEmpty(entityVo.getEntityCode())){
            entityVo.setEntityCode("ENTITY_"+ HashUtil.fnvHash(entityVo.getEntityName()));
        }
        if(entityVo.getEntityType() == null || entityVo.getEntityType() == 0){
            entityVo.setEntityType(2);
        }
        if(StrUtil.isEmpty(entityVo.getOrganizationId())){
            entityVo.setOrganizationId(KnowledgeGraphOrganizationId);
        }
        if(StrUtil.isEmpty(entityVo.getTwinCode())){
            long fnv = HashUtil.fnvHash(entityVo.getTwinName());
            String twinCode = "DT_"+fnv;
            Object result = entityService.isTwinExists(twinCode);
            if(result != null){
                JSONObject resJson = new JSONObject(result.toString());
                if(resJson.getInt("code") != 100000){
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), entityVo.getTwinName()+"本体不存在");
                }
                entityVo.setTwinCode(twinCode);
            }
        }
        return addEntityAndPropertyRes(entityVo);
    }

    public APIResponse<Object> addEntityAndPropertyRes(EntityVo entityVo) {
        Map<String, Object> params = new HashMap<>();
        params.put("abilityCode", entityVo.getAbilityCode());
        params.put("entityName", entityVo.getEntityName());
        params.put("entityCode", entityVo.getEntityCode());
        params.put("entityType", entityVo.getEntityType());
        params.put("twinCode", entityVo.getTwinCode());
        params.put("twinName", entityVo.getTwinName());
        if(entityVo.getOrganizationId() != null && !entityVo.getOrganizationId().isEmpty()){
            params.put("organizationId", entityVo.getOrganizationId());
        }
        APIResponse response = null;
        String entityId = null;

        Object result = entityService.entityDetailsByCode(entityVo.getEntityCode());
        JSONObject entityJSON = new JSONObject(result.toString());
        if(entityJSON.has("data")){
            log.info("实体更新 code = {}, name = {}", entityVo.getEntityCode(), entityVo.getEntityName());
            entityJSON = entityJSON.getJSONObject("data");
            entityId = entityJSON.getString("id");
            params.put("entityId", entityId);
            gatewayService.executeResources("DigitalTwinEntityService", "updateOrganizationEntity", params);
        }else{
            log.info("实体添加 code = {}, name = {}", entityVo.getEntityCode(), entityVo.getEntityName());
            response = gatewayService.executeResources("DigitalTwinEntityService", "addOrganizationEntity", params);
            entityId = UserController.getOrgId(response);
            if(entityId == null){
                log.error("实体创建失败 message = {}", response);
                return APIResponse.failure(-1, response.getMsg());
            }
        }
        // 对齐实体 属性 不入图库 （已在 setPropertyValues 中判断）
        if(entityVo.getPropValues() != null && !entityVo.getPropValues().isEmpty()){
            for(EntitySetPropertyValuesDto dto : entityVo.getPropValues()){
                dto.setEntityCode(entityVo.getEntityCode());
                dto.setAbilityCode(entityVo.getAbilityCode());
                dto.setTwinCode(entityVo.getTwinCode());
                if(StrUtil.isEmpty(dto.getPropertyName())){
                    dto.setPropertyName(fixedPropertyCode);
                }
                response = setPropertyValues(dto);
                if(response.getData() != null && Objects.equals(response.getCode(), ResponseCode.SUCCESS.getCode())){
                    log.info("{}-{}-{} 属性值设置成功", entityVo.getTwinCode(), dto.getEntityCode(), dto.getPropertyName());
                }else{
                    log.error("{}-{}-{} 添加属性值失败 message = {}", entityVo.getTwinCode(), dto.getEntityCode(), dto.getPropertyName(), response);
                }
            }
        }
        if(entityVo.getEntityType() == 5){
            // 添加实体关系（此关系没有入图库）
            if(entityVo.getEdgeRelaData() != null){
                result = entityService.addUpdateEntityRela(entityVo.getAbilityCode(), entityVo.getTwinCode(), entityVo.getEdgeRelaData());
                entityJSON = new JSONObject(result.toString());
                log.info("实体关系添加结果 result = {}", entityJSON);
            }
            // 对齐逻辑
            entityService.similarityDetection(entityVo.getEntityCode());
        }

        JSONObject json = new JSONObject();
        json.put("entityId", entityId);
        json.put("entityCode", entityVo.getEntityCode());
        return APIResponse.success(entityId);
    }

    public void setPrompt(JSONObject jsonObject, EntityConfigVo vo) {
        // 系统提示词
        JSONArray promptArray = new JSONArray();
        JSONObject promptObj = new JSONObject();
        if (2 == vo.getAgentType()) {
            promptObj.put("systemPrompt", planMagicSystemPrompt);
        } else {
            promptObj.put("systemPrompt", magicSystemPrompt);
        }

        promptArray.put(promptObj);
        jsonObject.put("prompt", promptArray);
    }

    public void setReact(JSONObject jsonObject, EntityConfigVo vo) {
        // 反思提示词、反思最大轮数
        JSONArray reactArray = new JSONArray();
        JSONObject reactObj = new JSONObject();
        if (2 == vo.getAgentType()) {
            reactObj.put("userPrompt", planMagicNextStepPrompt);
            reactObj.put("maxSteps", planMagicMaxSteps);
        } else {
            reactObj.put("userPrompt", magicNextStepPrompt);
            reactObj.put("maxSteps", magicMaxSteps);
        }

        reactArray.put(reactObj);
        jsonObject.put("reAct", reactArray);
    }

    public void setDatasource(JSONObject jsonObject, EntityConfigVo vo) {
        // 数据源
        JSONArray array = new JSONArray();
        JSONObject obj = new JSONObject();
        if (2 == vo.getAgentType()) {
            obj.put("vllmDatasource", planMagicVLLMDatasource);
        } else {
            obj.put("vllmDatasource", magicVLLMDatasource);
        }
        array.put(obj);
        jsonObject.put("datasource", array);
    }

    @Override
    public APIResponse<Object> updateEntityNameAndProperty(EntitySetPropertyValuesDto dto) {

        if(StrUtil.isEmpty(dto.getAbilityCode())){
            dto.setAbilityCode(KnowledgeGraphAbilityCode);
        }

        if(StrUtil.isNotEmpty(dto.getEntityName())){
            Object result = entityService.entityDetailsByCode(dto.getEntityCode());
            JSONObject entityJSON = new JSONObject(result.toString());
            if(entityJSON.has("data")){
                entityJSON = entityJSON.getJSONObject("data");
                String entityId = entityJSON.getString("id");
                String entityName = entityJSON.getString("entityName");
                if(!dto.getEntityName().equals(entityName)){
                    Map<String, Object> params = new HashMap<>();
                    params.put("abilityCode", dto.getAbilityCode());
                    params.put("entityName", dto.getEntityName());
                    params.put("entityId", entityId);
                    params.put("entityCode", dto.getEntityCode());
                    params.put("organizationId", KnowledgeGraphOrganizationId);
                    log.info("实体更新 code = {}, dtoEntityName={} entityName = {}", dto.getEntityCode(), dto.getEntityName(), entityName);
                    gatewayService.executeResources("DigitalTwinEntityService", "updateOrganizationEntity", params);
                }
            }
        }
        if(dto.getAspectPropValues() != null && !dto.getAspectPropValues().isEmpty()){
            getAspectValues(dto);
        }
        entityService.merge(dto.getEntityCode());
        return APIResponse.success();
    }

}
