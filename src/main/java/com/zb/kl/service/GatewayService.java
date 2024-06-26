package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.kldtcommons.entity.dto.ResourcesServiceExecuteDto;
import com.zb.kl.kldtcommons.entity.dto.ServiceExecuteDto;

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

    /**
     * 调用孪生体方法
     * @param serviceExecuteDto
     * @return
     */
    APIResponse executeTwinBody(ServiceExecuteDto serviceExecuteDto);

    /**
     * 调用资源服务执行方法
     * @param resourcesServiceExecuteDto
     * @return
     */
    APIResponse executeResources(ResourcesServiceExecuteDto resourcesServiceExecuteDto);

}
