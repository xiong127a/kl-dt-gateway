package com.zb.kl.service;

/**
 * 负载策略
 */
public interface LoadService {

    String getServerIP(Long abilityId, Long processCode, String twinId);

    /**
     * 通过能力中心id和孪生体名字查询服务IP
     * @param abilityId
     * @param twinName
     * @return
     */
    String getServerIPByAbilityIdAndTwinName(Long abilityId, String twinName);

}
