package com.zb.kl.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.MyLocalDateTimeTypeHandler;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * magic agent智能体工具集
 * </p>
 *
 */
@Data
@TableName(value = "BUILDER.MAGIC_AGENT_USER_TOOLS", autoResultMap = true)
@ApiModel(value = "magic agent智能体工具集", description = "magic agent智能体工具集")
public class MagicAgentUserTools implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    @TableField("ID")
    private String id;

    /**
     * ENTITY_CODE
     */
    @ApiModelProperty("实体code")
    @TableField("ENTITY_CODE")
    private String entityCode;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @TableField("USER_ID")
    private String userId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TableField(value = "CREATE_TIME", typeHandler = MyLocalDateTimeTypeHandler.class)
    private LocalDateTime createTime;

    /**
     * 工具类型
     */
    @ApiModelProperty("工具类型:1-内置;2-自定义")
    @TableField("TOOL_TYPE")
    private String toolType;

    /**
     * 服务类型
     */
    @ApiModelProperty("服务类型：1-本地服务/边缘服务，2-远程服务，3-通用服务")
    @TableField("SERVICE_TYPE")
    private String serviceType;

    /**
     * 工具code
     */
    @ApiModelProperty("工具code,自定义,唯一")
    @TableField("TOOL_CODE")
    private String toolCode;

    /**
     * 工具id
     */
    @ApiModelProperty("工具id,山哥生成")
    @TableField("TOOL_ID")
    private String toolId;

    /**
     * 工具名称
     */
    @ApiModelProperty("工具名称")
    @TableField("TOOL_NAME")
    private String toolName;

    /**
     * 工具描述
     */
    @ApiModelProperty("工具描述")
    @TableField("TOOL_DESC")
    private String toolDesc;

    /**
     * 工具参数
     */
    @ApiModelProperty("工具参数")
    @TableField("TOOL_PARMS")
    private String toolParms;

    /**
     * 状态
     */
    @ApiModelProperty("工具状态:0-禁用;1-启用")
    @TableField("TOOL_STATE")
    private String toolState;

    /**
     * 工具类别
     */
    @ApiModelProperty("工具类别,Word,Excel,Ppt")
    @TableField("TOOL_CATEGORY")
    private String toolCategory;

}

