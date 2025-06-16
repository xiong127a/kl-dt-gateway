package com.zb.kl.model.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * @Author: wyt
 * @CreateTime: 2025-06-06  16:44
 * @Description: TODO
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EntityConfigVo {
    private String abilityCode;
    private String twinCode;
    private String entityCode;
    /**
     * 1:工具 2:配置
     */
    private Integer configType;
    private String configs;
    /**
     * 1:MagicAgent 2:PlanMagicAgent
     */
    private Integer agentType;
}
