package com.zb.kl.service;

import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.kldtcommons.entity.dto.EntityAlias;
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

    Object countTwinEntity(List<String> arrangeTwinIdList);

    Object filesUpload(String id, String fileName, File file);

    Object getTwinEntityVoList(String twinCode, String abilityCode);

    Object organizationTree(String abilityCode, String queryParam);

    Object deleteOrganization(String abilityCode, String id);

    Object entityDetails(String id);

    Object getAllElementTwin(Integer entityType);

    Object countEntityByAbilityCode(String abilityCode);

    Object getDigitalTwinEntityList(TwinEntityQuery twinEntityQuery);

    Object getEntityByTwinCodes(String twinCodes, Integer entityType);

    Object getAbilityAllEntity(String abilityCode);

    Object saveEntityAlias(@RequestBody EntityAlias entityAlias);

    Object getEntityByOrganization(String abilityCode, String organizationId, Long pageNo, Long pageSize);

    Object queryOtherEntities(String abilityCode, String currentTwinCode, String currentEntityCode, String entityName);
}
