package com.zb.kl.service;

/**
 * 负载策略
 */
public interface LoadService {

    /**
     *
     */
    String getServerIP(Long abilityId, Long processCode, String twinId);

}
