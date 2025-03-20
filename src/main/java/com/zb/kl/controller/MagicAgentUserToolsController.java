package com.zb.kl.controller;

import com.alibaba.fastjson.JSON;
import com.zb.kl.common.APIResponse;
import com.zb.kl.model.entity.MagicAgentUserTools;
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
    private IMagicAgentUserToolsService magicAgentUserToolsService;

    @ApiOperation(value = "保存用户制作的工具集", notes = "保存用户制作的工具集")
    @PostMapping(value = "/saveMagicAgentUserTool")
    public APIResponse<String> saveMagicAgentUserTool(@RequestBody MagicAgentUserTools vo) {
        log.info("MagicAgentUserToolsController.saveMagicAgentUserTool:保存MagicAgentUserTools的请求参数为:{}", JSON.toJSON(vo));
        magicAgentUserToolsService.saveMagicAgentUserTool(vo);
        return APIResponse.success("保存成功!");
    }

    @ApiOperation(value = "编辑工具", notes = "编辑工具")
    @PostMapping(value = "/updateMagicAgentUserTool")
    public APIResponse<String> updateMagicAgentUserTool(@RequestBody MagicAgentUserTools vo) {
        log.info("MagicAgentUserToolsController.updateMagicAgentUserTool: 更新MagicAgentUserTools的请求参数为:{]", JSON.toJSON(vo));
        return magicAgentUserToolsService.updateMagicAgentUserTool(vo);
    }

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

    @ApiOperation(value = "更新工具状态", notes = "更新工具状态")
    @PostMapping(value = "/updateToolState")
    public APIResponse<String> updateToolState(@RequestParam String id, @RequestParam String toolState) {
        log.info("MagicAgentUserToolsController.updateToolState: 更新MagicAgentUserTools的请求参数为: id={}, toolState={}", id, toolState);
        magicAgentUserToolsService.updateToolState(id, toolState);
        return APIResponse.success("更新成功");
    }

}