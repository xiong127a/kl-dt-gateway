package com.zb.kl.model.vo;

import com.zb.kl.kldtcommons.entity.dto.EntitySetPropertyValuesDto;
import com.zb.kl.kldtppp.entity.dto.nebula.KnowledgeGraphEdgeDataInsertDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-12  14:39
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityVo {
    String id;
    String abilityCode;
    String entityName;
    String entityCode;
    Integer entityType;
    String twinCode;
    String twinName;
    String organizationId;
    KnowledgeGraphEdgeDataInsertDto edgeRelaData;
    List<EntitySetPropertyValuesDto> propValues;
}
