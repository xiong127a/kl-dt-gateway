package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.*;
import com.zb.kl.kldtppp.entity.dto.TSDBCommonQueryDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSingleAspectQueryDto;
import com.zb.kl.model.vo.EntityConfigVo;
import com.zb.kl.model.vo.EntityVo;

/**
 * @date 2024/9/11 15:00
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface TwinService {
    APIResponse<Object> getAllValues(EntityServiceExecuteDto serviceExecuteDto);

    APIResponse<Object> getRelationEntityCode(EntityServiceExecuteDto serviceExecuteDto);

    APIResponse<Object> setPropertyValues(EntitySetPropertyValuesDto serviceExecuteDto);

    APIResponse<Object> setRelationEntityCode(EntitySetRelationDto serviceExecuteDto);

    APIResponse<Object> removeRelationEntityCode(EntityRelationDto serviceExecuteDto);

    APIResponse<Object> getAspectPropertiesValueHis(TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto);

    APIResponse<Object> getPropertiesValueHis(TSDBCommonQueryDto tsdbCommonQueryDto);

    APIResponse<Object> getAspectValues(EntitySetPropertyValuesDto serviceExecuteDto);

    APIResponse<Object> setConfigurationData(EntityConfigVo vo);

    APIResponse<Object> getConfigurationData(String abilityCode, String twinCode, String entityCode);

    APIResponse<Object> addEntityAndProperty(EntityVo entityVo);

    APIResponse<Object> updateEntityNameAndProperty(EntitySetPropertyValuesDto serviceExecuteDto);
}
