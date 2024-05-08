package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;

/**
 * 轮询
 */
public interface GatewayService {

    /**
     * 网关接口调用
     * @param requestParamDto
     * @return
     */
    public APIResponse invoke(RequestParamDto requestParamDto);

}
