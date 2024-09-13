package com.zb.kl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.*;
import com.zb.kl.model.entity.NodeView;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.TwinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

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
    private final GatewayService gatewayService;

    private final ObjectMapper objectMapper;

    private static final List<String> properties = Lists.newArrayList("code", "name", "description", "parentName");

    @Override
    public APIResponse getAllValues(EntityServiceExecuteDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "getAllValues", requestRequestParams);

        if (response.getData() != null) {
            log.info("Response[{}].",response);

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

                    propertyEntry.setValue(formatData);
                }

                ((Map) response.getData()).put("data", list);
            }

        }

        return response;
    }

    @Override
    public APIResponse getRelationEntityCode(EntityServiceExecuteDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        APIResponse response = gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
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
                    children.add(NodeView.EntityNode.builder()
                            .relationCode(Convert.toStr(relationEntityMap.get("relationEntityCode")))
                            .relationName(Convert.toStr(relationEntityMap.get("relationName")))
                            .entityCode(Convert.toStr(relationEntityMap.get("relationEntityCode")))
                            .entityName(Convert.toStr(relationEntityMap.get("relationEntityName")))
                            .build());
                }

                nodeView.setChildren(children);
            }
        }

        return APIResponse.success(nodeView);
    }

    @Override
    public APIResponse setPropertyValues(EntitySetPropertyValuesDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setPropertyValues", requestRequestParams);
    }

    @Override
    public APIResponse setRelationEntityCode(EntitySetRelationDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setRelationEntityCode", requestRequestParams);
    }

    @Override
    public APIResponse removeRelationEntityCode(EntityRelationDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "removeRelationEntityCode", requestRequestParams);
    }

    @Override
    public APIResponse setNonStructuralValue(EntitySetPropertyValueDto serviceExecuteDto) {
        Map<String, Object> requestRequestParams = BeanUtil.copyProperties(serviceExecuteDto, Map.class);

        return gatewayService.executeTwinBody(serviceExecuteDto.getAbilityCode(), serviceExecuteDto.getTwinCode(),
                serviceExecuteDto.getEntityCode(), "setNonStructuralValue", requestRequestParams);
    }
}
