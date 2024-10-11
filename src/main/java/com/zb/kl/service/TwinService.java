package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.*;
import com.zb.kl.kldtppp.entity.dto.TSDBCommonQueryDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSingleAspectQueryDto;

/**
 * @date 2024/9/11 15:00
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface TwinService {
    APIResponse getAllValues(EntityServiceExecuteDto serviceExecuteDto);

    APIResponse getRelationEntityCode(EntityServiceExecuteDto serviceExecuteDto);

    APIResponse setPropertyValues(EntitySetPropertyValuesDto serviceExecuteDto);

    APIResponse setRelationEntityCode(EntitySetRelationDto serviceExecuteDto);

    APIResponse removeRelationEntityCode(EntityRelationDto serviceExecuteDto);

    APIResponse getAspectPropertiesValueHis(TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto);

    APIResponse getPropertiesValueHis(TSDBCommonQueryDto tsdbCommonQueryDto);
}
