package com.zb.kl.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.service.GatewayService;
import com.zb.kl.service.TwinEntityService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-11  11:18
 * @Description: TODO
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    private final GatewayService gatewayService;
    private final TwinEntityService twinEntityService;
    public UserController(GatewayService gatewayService, TwinEntityService twinEntityService) {
        this.gatewayService = gatewayService;
        this.twinEntityService = twinEntityService;
    }

    @Value("${SuperAgent.abilityCode}")
    private String agentAbilityCode;

    @GetMapping("/generatePlanAgentAndDocs")
    public APIResponse generatePlanAgentAndDocs(String userId, String phoneNum, String abilityCode){
        if(StrUtil.isEmpty(abilityCode)){
            abilityCode = agentAbilityCode;
        }

        // 创建组织元素
        String entityCode = "ENTITY_"+userId+"_"+phoneNum+"_"+IdUtil.getSnowflakeNextId();
        Map<String, Object> params = new HashMap<>();
        params.put("abilityCode", abilityCode);
        params.put("entityName", "超级智能体");
        params.put("entityCode", entityCode);
        params.put("entityType", 1);
        params.put("twinCode", "DT_organization");
        params.put("twinName", "组织");
        // 超级智能体
        APIResponse response = null;
        String superOrgId = getEntity(abilityCode, "超级智能体", 1);
        if(superOrgId == null){
            response = gatewayService.executeResources("DigitalTwinEntityService", "addOrganizationEntity", params);
            superOrgId = getOrgId(response);
            System.out.println("超级智能体创建成功 superOrgId = "+superOrgId);
            if(superOrgId == null){
                log.error("超级智能体创建失败 message = {}", response);
                return APIResponse.failure(-1, "超级智能体创建失败");
            }
        }

        // 用户文档库
        entityCode = "ENTITY_"+userId+"_"+phoneNum+"_"+IdUtil.getSnowflakeNextId();
        params.put("entityName", "用户文档库");
        params.put("entityCode", entityCode);
        String userOrgId = getEntity(abilityCode, "用户文档库", 1);
        if(userOrgId == null){
            response = gatewayService.executeResources("DigitalTwinEntityService", "addOrganizationEntity", params);
            userOrgId = getOrgId(response);
            if(userOrgId == null){
                log.error("用户文档库创建失败 message = {}", response);
                return APIResponse.failure(-1, "用户文档库创建失败");
            }
        }

        // 创建文档库
        entityCode = "ENTITY_"+userId+"_"+phoneNum+"_"+IdUtil.getSnowflakeNextId();
        params.put("entityName", "文档库_"+phoneNum);
        params.put("entityCode", entityCode);
        params.put("entityType", 2);
        params.put("twinCode", "FileRepository");
        params.put("twinName", "文档库");
        params.put("organizationId", userOrgId);
        response = gatewayService.executeResources("DigitalTwinEntityService", "addOrganizationEntity", params);
        if(response == null || response.getCode() == -1){
            log.error("文档库创建失败 message = {}", response);
            return APIResponse.failure(-1, "文档库创建失败");
        }

        // 创建规划智能体
        entityCode = "ENTITY_"+userId+"_"+phoneNum+"_"+IdUtil.getSnowflakeNextId();
        params.put("entityName", "超级智能体_"+phoneNum);
        params.put("entityCode", entityCode);
        params.put("twinCode", "CollaborativePlanningAgent");
        params.put("twinName", "规划智能体");
        params.put("organizationId", superOrgId);
        response = gatewayService.executeResources("DigitalTwinEntityService", "addOrganizationEntity", params);
        if(response == null || response.getCode() == -1){
            log.error("文档库创建失败 message = {}", response);
            return APIResponse.failure(-1, "文档库创建失败");
        }
        return APIResponse.success("创建成功！");
    }

    public static String getOrgId(APIResponse response){
        if(response.getData() != null && Objects.equals(response.getCode(), ResponseCode.SUCCESS.getCode())){
            JSONObject result = (JSONObject) response.getData();
            if(result.containsKey("data")){
                JSONArray array = result.getJSONArray("data");
                if(array != null && !array.isEmpty()){
                    JSONObject obj = array.getJSONObject(0);
                    return obj.getString("message");
                }
            }
        }
        return null;
    }

    public String getEntity(String abilityCode, String entityName, Integer entityType){
        Object result = twinEntityService.orgNameCheck(abilityCode, entityName, entityType);
        JSONObject jo = JSONObject.parseObject(result.toString());
        if(jo.getInteger("code") == 100000){
            JSONArray array = jo.getJSONArray("data");
            if(array != null && !array.isEmpty()){
                JSONObject obj = array.getJSONObject(0);
                if(obj != null && obj.containsKey("id")){
                    return obj.getString("id");
                }
            }
        }
        return null;
    }
}
