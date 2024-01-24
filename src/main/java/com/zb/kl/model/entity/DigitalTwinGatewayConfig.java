package com.zb.kl.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 孪生体关系的表
 * @TableName digital_twin_gateway_config
 */
@Data
@TableName(value ="digital_twin_gateway_config")
public class DigitalTwinGatewayConfig implements Serializable {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId
    private String id;

    /**
     * 流程实例id
     */
    private Integer flowId;

    /**
     * 孪生体id
     */
    private String twinId;

    /**
     * 孪生体所在服务器IP
     */
    private String serverIp;

    /**
     * 权重,数字越大越高
     */
    private Integer weight;

    /**
     * 孪生体使用状态:0-禁用;1-使用
     */
    private Integer dtUseFlag;

    /**
     * 孪生体锁状态(预留)
     */
    private Integer dtLockFlag;

    /**
     * 孪生体状态;0-禁用;1-使用
     */
    private Integer dtState;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;

    /**
     * 创建者的id
     */
    private String createUserId;

    /**
     * 更新者的id
     */
    private String updateUserId;

    /**
     * 备注
     */
    private String description;

}