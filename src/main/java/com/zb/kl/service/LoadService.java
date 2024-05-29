package com.zb.kl.service;

/**
 * 负载策略
 */
public interface LoadService {

    /**
     * 获取孪生体服务IP
     * @param abilityId
     * @param processCode
     * @param twinId
     * @return
     */
    String getServerIP(Long abilityId, Long processCode, String twinId);

    /**
     * 获取资源服务Ip
     * @return
     */
    String getResourceServiceServerIP();

    /**
     * 通过能力中心id和孪生体名字查询服务IP
     * @param abilityId
     * @param twinName
     * @return
     */
    String getServerIPByAbilityIdAndTwinName(Long abilityId, String twinName);

}
