package com.zb.kl.service;

import com.zb.kl.common.APIResponse;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.model.dto.DataSourceParamDTO;
import reactor.core.publisher.Flux;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * 轮询
 */
public interface GatewayService {

    /**
     * 网关接口调用，区分数字线程
     * @param requestParamDto
     * @return
     */
    //APIResponse invoke(RequestParamDto requestParamDto);

    /**
     * 通过twinCode初始化孪生体实体
     * @param requestParamDto
     * @return
     */
    APIResponse initTwinServiceByTwinCode(RequestParamDto requestParamDto);

    APIResponse executeTwinBody(String abilitycode, String twincode, String entitycode, String servicecode, Map<String, Object> params);

    APIResponse executeTwinBody(String abilitycode, String twincode, String entitycode, String servicecode, Map<String, Object> params, HttpServletRequest request, HttpServletResponse response);

    /**
     * 调用数字系统服务
     *
     * @param datasourceInstanceId
     * @param serviceCode
     * @param params
     * @return
     */
    APIResponse executeDataSourceService(String datasourceInstanceId, String serviceCode, Map<String, Object> params);

    APIResponse executeResources(String resourcecode, String servicecode, Map<String, Object> params);

    /**
     * engine服务接口调用
     * @param request
     * @return
     */
    APIResponse engineMethodInvoke(EngineMethodInvokeParamDto request);

    /**
     * 初始化数据源服务
     * @param request
     * @return
     */
    APIResponse initDatasourceService(DataSourceParamDTO request);

    /**
     * 销毁数据源服务
     * @param request
     * @return
     */
    APIResponse destroyDatasourceService(DataSourceParamDTO request);

    Flux<String> executeModelStreamService(String abilitycode, String twincode, String entitycode, String propCode, String function, Map<String, Object> params);

    APIResponse executeModelCommonService(String abilitycode, String twincode, String entitycode, String propCode, String function, Map<String, Object> params);
}
