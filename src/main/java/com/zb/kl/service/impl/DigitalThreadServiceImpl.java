package com.zb.kl.service.impl;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Const;
import com.zb.kl.enums.*;
import com.zb.kl.kldtcommons.enums.ComplementDependentMode;
import com.zb.kl.kldtcommons.enums.ExecutionOrder;
import com.zb.kl.model.dto.DigitalThreadStartDTO;
import com.zb.kl.model.entity.DigitalThreadEntity;
import com.zb.kl.model.vo.DigitalThreadStartRequest;
import com.zb.kl.service.DigitalThreadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

/**
 * 数字线程相关
 **/

@Slf4j
@RequiredArgsConstructor
@Service
public class DigitalThreadServiceImpl implements DigitalThreadService {

    @Value("${app.http.dolphin-start-process-url}")
    private String startDigitalThreadUrl;
    @Value("${app.dolphin.token}")
    private String dolphinToken;
    private final RestTemplateBuilder restTemplateBuilder;
    private final ObjectMapper objectMapper;

    /**
     * 通过数字线程code执行数字线程
     *
     * @param request
     * @return
     */
    @Override
    public APIResponse<Object> startDigitalThreadByCode(DigitalThreadStartDTO request) {
        return this.startProcessInstance(request.getAbilityCode(), request.getDigitalThreadCode(), null, CommandType.START_PROCESS, FailureStrategy.CONTINUE,
                "", TaskDependType.TASK_POST, WarningType.NONE, null, RunMode.RUN_MODE_SERIAL, Priority.MEDIUM, "default", "default", null, null, JSON.toJSONString(request.getStartParams()),
                null, 0, 0, ComplementDependentMode.OFF_MODE, 1, false, ExecutionOrder.DESC_ORDER
        );
    }

    /**
     * 执行数字线程
     *
     * @param projectCode
     * @param processDefinitionCode
     * @param scheduleTime
     * @param execType
     * @param failureStrategy
     * @param startNodeList
     * @param taskDependType
     * @param warningType
     * @param warningGroupId
     * @param runMode
     * @param processInstancePriority
     * @param workerGroup
     * @param tenantCode
     * @param environmentCode
     * @param timeout
     * @param expectedParallelismNumber
     * @param dryRun
     * @param testFlag
     * @param complementDependentMode
     * @param version
     * @param allLevelDependent
     * @param executionOrder
     */
    public APIResponse startProcessInstance(long projectCode, long processDefinitionCode, String scheduleTime, CommandType execType, FailureStrategy failureStrategy,
                                            String startNodeList, TaskDependType taskDependType, WarningType warningType, Integer warningGroupId, RunMode runMode,
                                            Priority processInstancePriority, String workerGroup, String tenantCode, Long environmentCode, Integer timeout, String startParams,
                                            Integer expectedParallelismNumber, int dryRun, int testFlag, ComplementDependentMode complementDependentMode,
                                            Integer version, boolean allLevelDependent, ExecutionOrder executionOrder) {

        // 启动多分
        RestTemplate restTemplate;
        try {
            restTemplate = this.restTemplateBuilder.build();

            DigitalThreadStartRequest request = DigitalThreadStartRequest.builder()
                    .userId(110252L)
                    .username("tenant_admin")
                    .projectCode(projectCode)
                    .digitalThreadCode(processDefinitionCode)
                    .timeout(timeout)
                    .scheduleTime(scheduleTime)
                    .failureStrategy(failureStrategy)
                    .startNodeList(startNodeList)
                    .taskDependType(taskDependType)
                    .warningType(warningType)
                    .warningGroupId(warningGroupId)
                    .runMode(runMode)
                    .processInstancePriority(processInstancePriority)
                    .workerGroup(workerGroup)
                    .tenantCode(tenantCode)
                    .environmentCode(environmentCode)
                    .timeout(timeout)
                    .startParams(startParams)
                    .expectedParallelismNumber(expectedParallelismNumber)
                    .dryRun(dryRun)
                    .testFlag(testFlag)
                    .complementDependentMode(complementDependentMode)
                    .version(version)
                    .allLevelDependent(allLevelDependent)
                    .executionOrder(executionOrder)
                    .build();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add(Const.DOLPHIN_TOKEN, this.dolphinToken);
            String body = this.objectMapper.writeValueAsString(request);
            HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

            APIResponse response = restTemplate.postForObject(this.startDigitalThreadUrl, requestEntity, APIResponse.class);
            if (ObjectUtils.isEmpty(response) || response.getFailed()) {
                log.info("启动数据线程失败,错误信息={}", response.getMsg());
                //throw new GlobalException(ResponseEnum.DIGITAL_THREAD_START_FAILURE, digitalThread.getName());
                return APIResponse.failure(response.getCode(), response.getMsg());
            }
        } catch (Exception e) {
            log.error("调用DS执行接口异常,e={}", e);
            //throw new GlobalException(ResponseEnum.DIGITAL_THREAD_START_FAILURE, digitalThread.getName(), e);
            return APIResponse.failure(-1, e.getMessage());
        }

        return APIResponse.success("执行数字线程成功！");
    }

}
