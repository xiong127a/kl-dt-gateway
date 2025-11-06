package com.zb.kl.service;

import com.zb.kl.kldtcommons.entity.LLMChat;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.entity.dto.EntityAlias;
import com.zb.kl.kldtppp.entity.dto.nebula.*;
import com.zb.kl.model.vo.LLMConfigurationVo;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.File;
import java.util.List;

/**
 * @date 2024/8/1 10:07
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface TwinEntityService {
    Object findPage(TwinEntityQuery twinEntityQuery);

    Object deleteById(String id);

    Object deleteEntityByCode(List<String> entityCode);

    Object countTwinEntity(List<String> arrangeTwinIdList);

    Object filesUpload(String id, String fileName, File file);

    Object getTwinEntityVoList(String twinCode, String abilityCode);

    Object organizationTree(String abilityCode, String queryParam);

    Object deleteOrganization(String abilityCode, String id);

    Object entityDetails(String id);

    Object entityDetailsByCode(String code);

    Object getAllElementTwin(String abilityCode);

    Object countEntityByAbilityCode(String abilityCode);

    Object getDigitalTwinEntityList(TwinEntityQuery twinEntityQuery);

    Object getEntityByTwinCodes(String twinCodes, Integer entityType);

    Object getAbilityAllEntity(String abilityCode);

    Object saveEntityAlias(@RequestBody EntityAlias entityAlias);

    Object getEntityByOrganization(String abilityCode, String organizationId, Long pageNo, Long pageSize, String entityNameParam);

    Object queryOtherEntities(String abilityCode, String currentTwinCode, String currentEntityCode, String entityName);

    Object manageCenterAddEntity(String abilityCode, String organizationIds, String entityIds, int entityType, String relationCode, String relationName);

    Object updateManageCenterEntity(String abilityCode, String entityId, Integer entityType, String organizationIds, String alias);

    Object removeManageCenterEntity(String abilityCode, String entityId);

    Object deleteDataTable(String twinCode, String propCodes);

    Object getLLMChatList(String userId, String entityCode, Long pageNo, Long pageSize);
    Object getLlmChatHistory(String sessionId);
    Object deleteLLMChat(String id);

    Object updateLLMChat(LLMChat llmChat);

    Object getDigitalTwinEntity(TwinEntityQuery twinEntityQuery);

    Object doubleNameCheck(String entityName, String userId, String twinCode);

    Object updateLLMConfiguration(LLMConfigurationVo vo);

    Object orgNameCheck(String abilityCode, String entityName, Integer entityType);

    Object addKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeColumnsDto request);

    Object deleteKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeColumnsDto request);

    Object insertKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataInsertDto request);
    Object deleteKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataDeleteDto request);

    Object isTwinExists(String twinCode);

    Object getTwinEntityProperty(TwinEntityQuery query);

    Object entityPropertyDetails(String entityId, String propertyCode);

    Object getKnowledgeGraphEdgeColumns(KnowledgeGraphEdgeCreateDto request);

    Object getKnowledgeGraphEdgeData(KnowledgeGraphEdgeDataQueryDto request);

    Object dimEntityName(String entityName, Long pageNo, Long pageSize);

    void entityPropertyToVectorDB(String entityId);
    Object knowledgeTraceability(String taskId);

    Object similarityPage(String twinCode, String entityName, Long pageNo, Long pageSize);

    Object similarityDeleteById(String id);

    Object similarityDetailsPage(String id, Long pageNo, Long pageSize);

    Object similarityDetails(String id);

    Object similarityComboBox(String id);

    Object entityBlendIgnore(String id, String entityId);

    Object merge(String entityCode);

    Object getRelationProperties(KnowledgeGraphEdgeCreateDto request);

    Object addUpdateEntityRela(String abilityCode, String twinCode, KnowledgeGraphEdgeDataInsertDto dto);

    Object similarityDetection(String entityCode);
}
