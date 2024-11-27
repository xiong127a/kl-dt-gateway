package com.zb.kl.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/31 11:24
 * @description: digital thread request
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadRequest implements Serializable {

    private static final long serialVersionUID = -8765621966930760874L;

    private Long userId;

    private String username;

    //项目 code(能力中心id)
    private Long projectCode;

    //所属实体code
    private String belongEntityCode;

    //数字线程 code
    private Long digitalThreadCode;

    //数字线程版本
    private Integer digitalThreadVersion;

    private Integer timeout;

}
