package com.zb.kl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.Const;
import com.zb.kl.enums.LoadStrategyEnum;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.entity.dto.EntityAlias;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.utils.HttpClient;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtppp.entity.dto.nebula.*;
import com.zb.kl.model.vo.LLMConfigurationVo;
import com.zb.kl.service.LoadService;
import com.zb.kl.service.TwinEntityService;
import com.zb.kl.service.ZkServiceDiscoveryImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @date 2024/8/1 10:07
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Service
public class TwinEntityServiceImpl implements TwinEntityService {
    @Resource
    private ObjectMapper objectMapper;

    @Resource
    ZkServiceDiscoveryImpl zkServiceDiscovery;

    @Value("${KnowledgeGraph.abilityCode}")
    private String KnowledgeGraphAbilityCode;
    @Value("${KnowledgeGraph.OrganizationId}")
    private String KnowledgeGraphOrganizationId;
    @Value("${KnowledgeGraph.PropertyCode}")
    private String fixedPropertyCode;
    @Value("${KnowledgeGraph.OrganizationCode}")
    private String organizationCode;

    @Override
    public Object findPage(TwinEntityQuery twinEntityQuery) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/findPage";

        String response;
        try {
            Map<String, Object> map = BeanUtil.beanToMap(twinEntityQuery);
            if (StrUtil.isNotEmpty(twinEntityQuery.getName())) {
                String encodedName = URLEncoder.encode(twinEntityQuery.getName(), StandardCharsets.UTF_8);
                map.put("name", encodedName);
            }
            response = HttpRequest.get(url).form(map).charset(StandardCharsets.UTF_8).execute().body();
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }

        try {
            return objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @param twinEntityQuery
     * @return
     */
    @Override
    public Object getDigitalTwinEntityList(TwinEntityQuery twinEntityQuery) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getDigitalTwinEntityList";

        String response;
        try {
            Map<String, Object> map = BeanUtil.beanToMap(twinEntityQuery);
            if (StrUtil.isNotEmpty(twinEntityQuery.getName())) {
                String encodedName = URLEncoder.encode(twinEntityQuery.getName(), StandardCharsets.UTF_8);
                map.put("name", encodedName);
            }
            response = HttpRequest.get(url).form(map).charset(StandardCharsets.UTF_8).execute().body();
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }

        try {
            return objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object deleteById(String id) {
        String serverIP = null;
        try {
            Object obj = entityDetails(id);
            Map<String, Object> entityDetails = objectMapper.readValue(obj.toString(), new TypeReference<>() {
            });
            String twinCode = (String) ((Map<String, Object>) entityDetails.get("data")).get("twinCode");


            //轮询获取服务器IP
            LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN);
            //通过能力中心id和孪生体名字查询服务IP
            RequestParamDto requestParamDto = new RequestParamDto();
            requestParamDto.setTwinCode(twinCode);
            serverIP = loadService.getServerIP(requestParamDto);
        } catch (Exception e) {
            log.error("查询实体详情信息失败，可能会导致数据表数据未删除掉", e);
        }

        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String ip = null != serverIP ? serverIP: engineIp;
        String url = "http://" + ip + ":7667/kunlun/instanceTwin/deleteById?id=" + id;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    /**
     * @param entityCodeList
     * @return
     */
    @Override
public Object deleteEntityByCode(List<String> entityCodeList) {
        List<String> failedEntities = new ArrayList<>();
        for (String entityCode : entityCodeList) {
            String serverIP = null;
            try {
                Object obj = entityDetailsByCode(entityCode);
                Map<String, Object> entityDetails = objectMapper.readValue(obj.toString(), new TypeReference<>() {
                });
                String twinCode = (String) ((Map<String, Object>) entityDetails.get("data")).get("twinCode");


                //轮询获取服务器IP
                LoadService loadService = LoadStrategyEnum.getByType(Const.TWIN_SERVICE_BY_TWIN_CODE_ROUND_ROBIN);
                //通过能力中心id和孪生体名字查询服务IP
                RequestParamDto requestParamDto = new RequestParamDto();
                requestParamDto.setTwinCode(twinCode);
                serverIP = loadService.getServerIP(requestParamDto);
            } catch (Exception e) {
                log.error("查询实体详情信息失败，可能会导致数据表数据未删除掉", e);
                failedEntities.add(entityCode);
                continue;
            }

            String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
            String ip = null != serverIP ? serverIP: engineIp;
            String url = "http://" + ip + ":7667/kunlun/instanceTwin/deleteEntityByCode";

            List<String> entityCodes = new ArrayList<>();
            entityCodes.add(entityCode);

            // 发送POST请求删除实体
            try (HttpResponse response = HttpRequest.post(url)
                    .body(JSON.toJSONString(entityCodes))
                    .execute()) {
                if (response.isOk()) {
                    log.info("实体删除成功，删除的实体数量: {}", entityCodes.size());
                } else {
                    log.error("实体删除失败，响应码: {}", response.getStatus());
                    failedEntities.add(entityCode);
                }
            } catch (Exception e) {
                log.error("实体删除异常，实体编码: {}", entityCode, e);
                failedEntities.add(entityCode);
            }
        }
        
        if (CollUtil.isNotEmpty(failedEntities)) {
            return Response.failure(-1, "部分实体删除失败: " + String.join(",", failedEntities));
        }
        return Response.success("实体删除成功");
    }

    @Override
    public Object countTwinEntity(List<String> arrangeTwinIdList) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/countTwinEntity";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(arrangeTwinIdList));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object filesUpload(String id, String fileName, File file) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/filesUpload/" + id;
        //调用方法入参
        Map<String, Object> params = Map.of("fileName", fileName, "file", file);
        HttpClient httpClient = new HttpClient();
        try {
            return httpClient.postForm(url, params);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getTwinEntityVoList(String twinCode, String abilityCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getTwinEntityVoList?twinCode=" + twinCode + "&abilityCode=" + abilityCode;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object organizationTree(String abilityCode, String queryParam) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        queryParam = URLEncoder.encode(queryParam, StandardCharsets.UTF_8);
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/organizationTree?abilityCode=" + abilityCode + "&queryParam=" + queryParam;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object deleteOrganization(String abilityCode, String id) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/deleteOrganization?abilityCode=" + abilityCode + "&id=" + id;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object entityDetails(String id) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/entityDetails?id=" + id;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object entityDetailsByCode(String code) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/entityDetailsByCode?code=" + code;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getAllElementTwin(String abilityCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getAllElementTwin?abilityCode=" + abilityCode;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object countEntityByAbilityCode(String abilityCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/countEntityByAbilityCode?abilityCode=" + abilityCode;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getEntityByTwinCodes(String twinCodes, Integer entityType) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getEntityByTwinCodes?twinCodes=" + twinCodes + "&entityType=" + entityType;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getAbilityAllEntity(String abilityCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getAbilityAllEntity?abilityCode=" + abilityCode;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object saveEntityAlias(EntityAlias entityAlias) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/saveEntityAlias";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(entityAlias));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getEntityByOrganization(String abilityCode, String organizationId, Long pageNo, Long pageSize, String entityNameParam) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getEntityByOrganization?abilityCode=" + abilityCode + "&organizationId=" + organizationId + "&pageNo=" + pageNo + "&pageSize=" + pageSize + "&entityNameParam=" + entityNameParam;
        log.info("getEntityByOrganization url = {}", url);
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object manageCenterAddEntity(String abilityCode, String organizationIds, String entityIds, int entityType, String relationCode, String relationName) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/manageCenterAddEntity?abilityCode=" + abilityCode + "&organizationIds=" + organizationIds + "&entityIds=" + entityIds + "&entityType=" + entityType + "&relationCode=" + relationCode + "&relationName=" + relationName;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object updateManageCenterEntity(String abilityCode, String entityId, Integer entityType, String organizationIds, String alias) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/updateManageCenterEntity?abilityCode=" + abilityCode + "&entityId=" + entityId + "&entityType=" + entityType + "&organizationIds=" + organizationIds + "&alias=" + alias;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object removeManageCenterEntity(String abilityCode, String entityId) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/removeManageCenterEntity?abilityCode=" + abilityCode + "&entityId=" + entityId;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object deleteDataTable(String twinCode, String propCodes) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/deleteDataTable?twinCode=" + twinCode + "&propCodes=" + propCodes;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getLLMChatList(String userId, String entityCode, Long pageNo, Long pageSize) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/LLMChat/getLLMChatList?pageNo=" + pageNo + "&pageSize=" + pageSize;
        if(StrUtil.isNotEmpty(userId)){
            url += "&userId="+userId;
        }
        if(StrUtil.isNotEmpty(entityCode)){
            url += "&entityCode="+entityCode;
        }
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getLlmChatHistory(String sessionId) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/LLMChat/getLlmChatHistory?sessionId=" + sessionId;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object deleteLLMChat(String id) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/LLMChat/deleteLLMChat?id=" + id;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object updateLLMChat(LLMChat llmChat) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/LLMChat/updateLLMChat";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(llmChat));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getDigitalTwinEntity(TwinEntityQuery twinEntityQuery) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getDigitalTwinEntity";

        String response;
        try {
            Map<String, Object> map = BeanUtil.beanToMap(twinEntityQuery);
            if (StrUtil.isNotEmpty(twinEntityQuery.getName())) {
                String encodedName = URLEncoder.encode(twinEntityQuery.getName(), StandardCharsets.UTF_8);
                map.put("name", encodedName);
            }
            response = HttpRequest.get(url).form(map).charset(StandardCharsets.UTF_8).execute().body();
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }

        try {
            return objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object doubleNameCheck(String entityName, String userId, String twinCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        entityName = URLEncoder.encode(entityName, StandardCharsets.UTF_8);
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/doubleNameCheck?entityName=" + entityName + "&userId=" + userId+ "&twinCode=" + twinCode;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object updateLLMConfiguration(LLMConfigurationVo vo) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/LLMChat/updateLLMConfiguration";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(vo));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object orgNameCheck(String abilityCode, String entityName, Integer entityType) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        entityName = URLEncoder.encode(entityName, StandardCharsets.UTF_8);
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/orgNameCheck?abilityCode="+abilityCode+"&entityName="+entityName+"&entityType="+entityType;
        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object addKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeColumnsDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/addKnowledgeGraphEdgeColumns";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object deleteKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeColumnsDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/deleteKnowledgeGraphEdgeColumns";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object insertKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataInsertDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/insertKnowledgeGraphEdgeData";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object deleteKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataDeleteDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/deleteKnowledgeGraphEdgeData";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object queryOtherEntities(String abilityCode, String currentTwinCode, String currentEntityCode, String entityName) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = String.format("http://%s:7667/kunlun/instanceTwin/queryOtherEntities?abilityCode=%s&currentTwinCode=%s&currentEntityCode=%s",
                engineIp, abilityCode, currentTwinCode, currentEntityCode);

        if (null != entityName && !entityName.isEmpty()) {
            url += "&entityName=" + URLEncoder.encode(entityName, StandardCharsets.UTF_8);
        }

        try {
            String responseStr = HttpUtil.get(url);

            return objectMapper.<Map<String, Object>>readValue(responseStr, new TypeReference<>() {
            });
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object isTwinExists(String twinCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/digitalTwin/isTwinExists?twinCode="+twinCode;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getTwinEntityProperty(TwinEntityQuery query) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/getTwinEntityProperty";

        String response;
        try {
            if(StrUtil.isEmpty(query.getAbilityCode())){
                query.setAbilityCode(KnowledgeGraphAbilityCode);
            }
            if(query.getEntityType() == null || query.getEntityType() == 0){
                query.setEntityType(2);
            }
            query.setOrganizationCode(organizationCode);
            query.setPropertyCode(fixedPropertyCode);
            Map<String, Object> map = BeanUtil.beanToMap(query);
            if (StrUtil.isNotEmpty(query.getName())) {
                String encodedName = URLEncoder.encode(query.getName(), StandardCharsets.UTF_8);
                map.put("name", encodedName);
            }
            response = HttpRequest.get(url).form(map).charset(StandardCharsets.UTF_8).execute().body();
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }

        try {
            return objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object entityPropertyDetails(String entityId, String propertyCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        if(StrUtil.isEmpty(propertyCode)){
            propertyCode = fixedPropertyCode;
        }
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/entityPropertyDetails?entityId="+entityId+"&propertyCode="+propertyCode;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeCreateDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/getKnowledgeGraphEdgeColumns";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    /**
     * @param request
     * @return
     */
    @Override
    public Object getRelationProperties(KnowledgeGraphEdgeCreateDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/getRelationProperties";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object getKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataQueryDto request) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/getKnowledgeGraphEdgeData";

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(request));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object dimEntityName(String entityName, Long pageNo, Long pageSize) {
        entityName = URLEncoder.encode(entityName, StandardCharsets.UTF_8);
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/dimEntityName?entityName="+entityName+"&pageNo="+pageNo+"&pageSize="+pageSize;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public void entityPropertyToVectorDB(String entityId) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/entityPropertyToVectorDB?entityId="+entityId;

        try {
            HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object knowledgeTraceability(String taskId) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/LLMChat/knowledgeTraceability?taskId="+taskId;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object similarityPage(String twinCode, String entityName, Long pageNo, Long pageSize) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/similarityPage?twinCode="+twinCode+"&entityName="+entityName+"&pageNo="+pageNo+"&pageSize="+pageSize;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object similarityDeleteById(String id) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/similarityDeleteById?id="+id;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object similarityDetailsPage(String id, Long pageNo, Long pageSize) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/similarityDetailsPage?id="+id+"&pageNo="+pageNo+"&pageSize="+pageSize;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object similarityDetails(String id) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/similarityDetails?id="+id;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object similarityComboBox(String id) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/similarityComboBox?id="+id;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object entityBlendIgnore(String id, String entityId) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/entityBlendIgnore?id="+id+"&entityId="+entityId;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object merge(String entityCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/nebulaGraph/merge?entityCode="+entityCode;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object addUpdateEntityRela(String abilityCode, String twinCode, KnowledgeGraphEdgeDataInsertDto dto) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/addUpdateEntityRela?abilityCode="+abilityCode+"&twinCode="+twinCode;

        try {
            return HttpUtil.post(url, objectMapper.writeValueAsString(dto));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object similarityDetection(String entityCode) {
        String engineIp = zkServiceDiscovery.getEngineIpSet().toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/similarityDetection?entityCode="+entityCode;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }
}
