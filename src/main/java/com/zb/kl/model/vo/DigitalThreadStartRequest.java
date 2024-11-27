package com.zb.kl.model.vo;

import com.zb.kl.enums.*;
import com.zb.kl.kldtcommons.enums.ComplementDependentMode;
import com.zb.kl.kldtcommons.enums.ExecutionOrder;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * 多分工作流执行接口
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DigitalThreadStartRequest extends DigitalThreadRequest {

    private static final long serialVersionUID = 3680795248954081628L;

    private FailureStrategy failureStrategy;

    String startNodeList;

    TaskDependType taskDependType;

    WarningType warningType;

    Integer warningGroupId;

    RunMode runMode;

    Priority processInstancePriority;

    String workerGroup;

    String tenantCode;

    Long environmentCode;

    Integer timeout;

    String scheduleTime;

    CommandType execType;

    String startParams;

    Integer expectedParallelismNumber;

    int dryRun;

    int testFlag;

    ComplementDependentMode complementDependentMode;

    Integer version;

    boolean allLevelDependent;

    ExecutionOrder executionOrder;

}
