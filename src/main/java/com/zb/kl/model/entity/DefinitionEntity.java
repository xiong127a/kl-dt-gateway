package com.zb.kl.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.kldtcommons.enums.FlagEnum;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * @author: guo hao
 * @date: 2024/1/11 11:42
 * @description: 定义 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DefinitionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = -9195014684513724252L;

    /**
     * 孪生能力中心 code
     */
    private Long projectCode;

    /**
     * 创建者用户 id
     */
    private Long userId;

    /**
     * 创建者用户名
     */
    private String username;

    /**
     * 修改者用户 id
     */
    private Long updateUserId;

    /**
     * 修改者用户名
     */
    private String updateUsername;

    /**
     * code
     */
    private Long code;

    /**
     * 名称
     */
    private String name;

    /**
     * 当前版本
     */
    private Integer version;

    /**
     * 可用标志 0: 不可用; 1: 可用
     */
    private FlagEnum flag;

    /**
     * 描述
     */
    private String description;

    /**
     * 旧版本
     */
    @TableField(exist = false)
    private Integer oldVersion;

}
