package com.zb.kl.service;

import com.zb.kl.common.Const;
import com.zb.kl.kldtcommons.entity.dto.EngineMethodInvokeParamDto;
import com.zb.kl.kldtcommons.entity.dto.RequestParamDto;
import com.zb.kl.util.IgniteCacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


/**
 * 数据源服务轮询策略
 */
@Slf4j
@Service
public class DatasourceServiceRoundRobinService implements LoadService{

    private static final Object lock = new Object();
    //网关请求计数
    private static Integer pos = 0;

    /**
     * 使用zk动态获取engine服务器IP
     * @return
     */
    @Override
    public String getDatasourceServiceServerIP(String datasourceInstanceId) {
        /**
         * String结构
         * 	key:DATASOURCE:[数字系统id]
         * 	value:[host]
         */
        Object ip = IgniteCacheUtil.getString(Const.DATASOURCE + datasourceInstanceId);
        return String.valueOf(ip);
    }

    /**
     * 获取资源服务Ip
     *
     * @return
     */
    @Override
    public String getResourceServiceServerIP() {
        return null;
    }

    /**
     * 获取孪生体服务IP
     *
     * @param requestParamDto
     * @return
     */
    @Override
    public String getServerIP(RequestParamDto requestParamDto) {
        return null;
    }

    /**
     * 通过能力中心id和孪生体名字查询服务IP
     *
     * @param abilityCode
     * @param twinCode
     * @return
     */
    @Override
    public String getServerIPByAbilityCodeAndTwinCode(Long abilityCode, String twinCode) {
        return null;
    }

    @Override
    public String getEngineMethodServerIP(EngineMethodInvokeParamDto request) {
        return null;
    }

}
