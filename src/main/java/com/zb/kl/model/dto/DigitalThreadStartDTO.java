package com.zb.kl.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.Map;

/**
 * @description: 启动数字线程入参
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadStartDTO {

    @Serial
    private static final long serialVersionUID = 9177979485039399713L;

    /**
     * 能力中心code
     */
    private Long abilityCode;

    /**
     * 数字线程code
     */
    private Long digitalThreadCode;

    /**
     * 启动参数
     */
    private Map<String, Object> startParams;

}
