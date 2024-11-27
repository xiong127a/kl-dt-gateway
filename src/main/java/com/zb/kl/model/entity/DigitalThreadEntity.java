package com.zb.kl.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtcommons.enums.ExecutionTypeEnum;
import com.zb.kl.kldtcommons.enums.LineStateEnum;
import com.zb.kl.kldtcommons.enums.RunningStateEnum;
import com.zb.kl.model.vo.PropertyVo;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:24
 * @description: 数字线程 entity
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("digital_thread_definition")
public class DigitalThreadEntity extends DefinitionEntity {

    @Serial
    private static final long serialVersionUID = 9177979485039399713L;

    /**
     * 孪生体所属实体code
     */
    private String belongEntityCode;

    /**
     * 孪生体所属实体名称
     */
    @TableField(exist = false)
    private String belongEntityName;

    /**
     * 发布撤销状态 0: 撤销; 1: 发布
     */
    private LineStateEnum releaseState;

    /**
     * 运行状态 0: 暂停; 1: 运行中; 2: 成功; 3: 失败
     */
    private RunningStateEnum runningState;

    /**
     * 执行类型 0: 并行; 1: 串行等待; 2: 串行抛弃; 3: 串行优先
     */
    private ExecutionTypeEnum executionType;

    /**
     * 告警组 id
     */
    private Integer warningGroupId;

    /**
     * 超时时间 单位：分钟
     */
    private Integer timeout;

    /**
     * 节点位置信息
     */
    private String locations;

    /**
     * 全局参数
     */
    private String globalParams;

    /**
     * 全局参数 list
     */
    @TableField(exist = false)
    private List<PropertyVo> globalParamList;

    /**
     * 全局参数 map (key-value)
     */
    @TableField(exist = false)
    private Map<String, String> globalParamMap;

    /**
     * 数字线程数量
     */
    @TableField(exist = false)
    private Integer digitalThreadNumber;

}
