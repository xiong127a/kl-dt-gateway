package com.zb.kl.model.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-04-24  15:31
 * @Description: TODO
 */

@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class LLMConfigurationVo {
    String entityId;
    String vllmDatasource;
    String systemPrompt;
    String nextStepPrompt;
    String toolCodeArray;
}
