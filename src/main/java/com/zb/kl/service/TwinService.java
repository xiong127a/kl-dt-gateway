package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.EntityRelationDto;
import com.zb.kl.kldtcommons.entity.dto.EntityServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetPropertyValuesDto;
import com.zb.kl.kldtcommons.entity.dto.EntitySetRelationDto;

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
}
