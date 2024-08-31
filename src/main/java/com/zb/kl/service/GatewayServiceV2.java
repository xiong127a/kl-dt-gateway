package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Map;

/**
 * 轮询
 */
public interface GatewayServiceV2 {

    /**
     * 网关接口调用
     * @param requestParamDto
     * @return
     */
    public APIResponse invoke(RequestParamDto requestParamDto);

    /**
     * @param abilitycode
     * @param twincode
     * @param entitycode
     * @param servicecode
     * @param params
     * @return
     */
    APIResponse executeTwinBody(Long abilitycode, String twincode, String entitycode, String servicecode, Map<String, Object> params);

    /**
     * 调用资源服务执行方法
     *
     * @param resourcecode
     * @param servicecode
     * @param params
     * @return
     */
    APIResponse executeResources(String resourcecode, String servicecode, Map<String, Object> params);


}
