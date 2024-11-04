package com.zb.kl.service;

import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;

/**
 * 负载策略
 */
public interface LoadService {

    /**
     * 获取孪生体服务IP
     * @param requestParamDto
     * @return
     */
    String getServerIP(RequestParamDto requestParamDto);

    /**
     * 通过能力中心id和孪生体名字查询服务IP
     *
     * @param abilityCode
     * @param twinCode
     * @return
     */
    String getServerIPByAbilityCodeAndTwinCode(Long abilityCode, String twinCode);

    /**
     * 获取数据源服务Ip
     * @return
     */
    String getDatasourceServiceServerIP(String datasourceInstanceId);

    /**
     * 获取资源服务Ip
     * @return
     */
    String getResourceServiceServerIP();

    /**
     * 获取engine服务IP
     * @param request
     * @return
     */
    String getEngineMethodServerIP(EngineMethodInvokeParamDto request);

}
