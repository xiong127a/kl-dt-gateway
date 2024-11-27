package com.zb.kl.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * @author: guo hao
 * @date: 2024/1/10 16:07
 * @description: base entity
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -1497452591165965226L;

    /**
     * id 主键 自增
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 逻辑删除 0: 未删除; 1: 已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private Date updateTime;

    /**
     * 当前页 默认 1
     */
    @TableField(exist = false)
    private Long currentPage = 1L;

    /**
     * 页面大小 默认 10
     */
    @TableField(exist = false)
    private Long pageSize = 10L;

}
