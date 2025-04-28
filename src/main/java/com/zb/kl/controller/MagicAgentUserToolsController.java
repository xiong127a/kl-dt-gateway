package com.zb.kl.controller;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.model.entity.MagicAgentUserTools;
import com.zb.kl.model.vo.MagicAgentUserToolsVo;
import com.zb.kl.service.IMagicAgentUserToolsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * MagicAgentUserTools 控制器
 */
@Slf4j
@Api(value = "MagicAgentUserTools", tags = "MagicAgentUserTools")
@RestController
@RequestMapping("/magicAgentUserTools")
public class MagicAgentUserToolsController {

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private IMagicAgentUserToolsService magicAgentUserToolsService;

    @ApiOperation(value = "查询工具集列表", notes = "查询工具集列表")
    @PostMapping(value = "/findPage")
    public APIResponse<PageInfo<MagicAgentUserTools>> findPage(@RequestBody MagicAgentUserToolsVo magicAgentUserToolsVo){
        try {
            log.info("MagicAgentUserToolsController.findPage Query : [{}]", objectMapper.writeValueAsString(magicAgentUserToolsVo));
            return APIResponse.success(magicAgentUserToolsService.findPage(magicAgentUserToolsVo));
        } catch (Exception e) {
            log.error("MagicAgentUserToolsController.findPage error,e={}", e);
            return APIResponse.failure(-1, String.format("MagicAgentUserToolsController.findPage error. Error reason is [%s]", e.getMessage()));
        }
    }

    @ApiOperation(value = "通过工具code集合和用户id查询工具集列表", notes = "通过工具code集合和用户id查询工具集列表")
    @PostMapping(value = "/findToolsPageByToolCodesAndUserId")
    public APIResponse<PageInfo<MagicAgentUserToolsVo>> findToolsPageByToolCodesAndUserId(@RequestParam List<String> toolCodes, @RequestParam String userId,
                                                                                       @RequestParam Long pageNo, @RequestParam Long pageSize){
        try {
            return APIResponse.success(magicAgentUserToolsService.findToolsPageByToolCodesAndUserId(toolCodes, userId, pageNo, pageSize));
        } catch (Exception e) {
            log.error("MagicAgentUserToolsController.findToolsPageByToolCodesAndUserId error,e={}", e);
            return APIResponse.failure(-1, String.format("MagicAgentUserToolsController.findToolsPageByToolCodesAndUserId error. Error reason is [%s]", e.getMessage()));
        }
    }


    @ApiOperation(value = "通过实体code和用户id查询工具集列表", notes = "通过实体code和用户id查询工具集列表")
    @PostMapping(value = "/findToolsPageByEntiyCodeAndUserId")
    public APIResponse<PageInfo<MagicAgentUserToolsVo>> findToolsPageByEntiyCodeAndUserId(
            @RequestParam String entityCode, 
            @RequestParam String userId,
            @RequestParam Long pageNo, 
            @RequestParam Long pageSize,
            @RequestParam(required = false) String toolName) {
        try {
            return APIResponse.success(magicAgentUserToolsService.findToolsPageByEntiyCodeAndUserId(entityCode, userId, pageNo, pageSize, toolName));
        } catch (Exception e) {
            log.error("MagicAgentUserToolsController.findToolsPageByEntiyCodeAndUserId error,e={}", e);
            return APIResponse.failure(-1, String.format("MagicAgentUserToolsController.findToolsPageByEntiyCodeAndUserId error. Error reason is [%s]", e.getMessage()));
        }
    }

    @ApiOperation(value = "保存用户制作的工具集", notes = "保存用户制作的工具集")
    @PostMapping(value = "/saveMagicAgentUserTool")
    public APIResponse<String> saveMagicAgentUserTool(@RequestBody MagicAgentUserTools vo) {
        log.info("MagicAgentUserToolsController.saveMagicAgentUserTool:保存MagicAgentUserTools的请求参数为:{}", JSON.toJSON(vo));
        return magicAgentUserToolsService.saveMagicAgentUserTool(vo);
    }

    @ApiOperation(value = "通过工具集code更新工具", notes = "通过工具集code更新工具")
    @PostMapping(value = "/updateMagicAgentUserToolByToolCode")
    public APIResponse<String> updateMagicAgentUserToolByToolCode(@RequestBody MagicAgentUserTools vo) {
        log.info("MagicAgentUserToolsController.updateMagicAgentUserToolByToolCode: 更新MagicAgentUserTools的请求参数为:{]", JSON.toJSON(vo));
        return magicAgentUserToolsService.updateMagicAgentUserToolByToolCode(vo);
    }

    @ApiOperation(value = "通过工具code集合删除工具集", notes = "通过工具code集合删除工具集")
    @PostMapping(value = "/deleteMagicAgentUserToolsByToolCodes")
    public APIResponse<String> deleteMagicAgentUserToolsByToolCodes(@RequestBody List<String> toolCodes) {
        log.info("MagicAgentUserToolsController.deleteMagicAgentUserToolsByToolCodes: 删除MagicAgentUserTools的请求参数为: toolCodes={}", toolCodes);
        return magicAgentUserToolsService.deleteMagicAgentUserToolsByToolCodes(toolCodes);
    }

    @ApiOperation(value = "校验工具是否存在", notes = "通过实体code和工具名称校验工具是否存在")
    @PostMapping(value = "/checkToolExistsByEntityCodeAndToolName")
    public APIResponse<Boolean> checkToolExistsByEntityCodeAndToolName(
            @RequestParam String entityCode,
            @RequestParam String toolName) {
        try {
            return APIResponse.success(magicAgentUserToolsService.checkToolExistsByEntityCodeAndToolName(entityCode, toolName));
        } catch (Exception e) {
            log.error("MagicAgentUserToolsController.checkToolExistsByEntityCodeAndToolName error,e={}", e);
            return APIResponse.failure(-1, String.format("MagicAgentUserToolsController.checkToolExistsByEntityCodeAndToolName error. Error reason is [%s]", e.getMessage()));
        }
    }

    /*********************************************以下为备用************************************************************/
    @ApiOperation(value = "通过多个ID查询工具集列表", notes = "通过多个ID查询工具集列表")
    @PostMapping(value = "/getMagicAgentUserToolsByIds")
    public APIResponse<List<MagicAgentUserTools>> getMagicAgentUserToolsByIds(@RequestBody List<String> ids) {
        log.info("MagicAgentUserToolsController.getMagicAgentUserToolsByIds: 查询MagicAgentUserTools的请求参数为: ids={}", ids);
        List<MagicAgentUserTools> magicAgentUserToolsList = magicAgentUserToolsService.getMagicAgentUserToolsByIds(ids);
        return APIResponse.success(magicAgentUserToolsList);
    }

    @ApiOperation(value = "通过ID删除工具", notes = "通过ID删除工具")
    @GetMapping(value = "/deleteMagicAgentUserToolsById/{id}")
    public APIResponse<String> deleteMagicAgentUserToolsById(@PathVariable String id) {
        log.info("MagicAgentUserToolsController.deleteMagicAgentUserToolsById: 删除MagicAgentUserTools的请求参数为: id={}", id);
        magicAgentUserToolsService.deleteMagicAgentUserToolsById(id);
        return APIResponse.success("删除成功");
    }

}