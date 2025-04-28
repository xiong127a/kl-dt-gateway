package com.zb.kl.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.model.entity.MagicAgentUserTools;
import com.zb.kl.model.vo.MagicAgentUserToolsVo;
import com.zb.kl.service.IMagicAgentUserToolsService;
import com.zb.kl.service.ZkServiceDiscoveryImpl;
import com.zb.kl.util.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MagicAgentUserToolsServiceImpl extends ServiceImpl<MagicAgentUserToolsMapper, MagicAgentUserTools> implements IMagicAgentUserToolsService {

    private final MagicAgentUserToolsMapper magicAgentUserToolsMapper;

    @Override
    public APIResponse saveMagicAgentUserTool(MagicAgentUserTools magicAgentUserTools) {
        // 检查同一用户下是否存在相同的工具名称,去掉，不需要校验了
        /*if (existsByUserIdAndToolName(magicAgentUserTools.getUserId(), magicAgentUserTools.getToolName())) {
            return APIResponse.failure(-1, "同一用户下工具名称不能重复");
        }*/

        magicAgentUserTools.setId(UUID.randomUUID().toString());
        magicAgentUserTools.setCreateTime(java.time.LocalDateTime.now());
        magicAgentUserTools.setToolState("1");//新建时为启用
        /**
         * 自定义工具的code为空时，自动生成
         * 对于山哥智能体是没有code的，自己生成一个
         */
        String toolCode = null;
        if (StrUtil.isEmpty(magicAgentUserTools.getToolCode())) {
            toolCode = "magicAgentTool_" + UUID.randomUUID();
        }else{
            toolCode = magicAgentUserTools.getToolCode();
        }
        magicAgentUserTools.setToolCode(toolCode);
        if (save(magicAgentUserTools)) {
            return APIResponse.success(toolCode);
        } else {
            return APIResponse.failure(-1, "添加失败！");
        }
    }

    @Override
    public List<MagicAgentUserTools> getMagicAgentUserToolsByIds(List<String> ids) {
        return listByIds(ids);
    }

    @Override
    public void deleteMagicAgentUserToolsById(String id) {
        removeById(id);
    }

    @Override
    public APIResponse deleteMagicAgentUserToolsByToolCodes(List<String> toolCodes) {
        magicAgentUserToolsMapper.deleteByToolCodes(toolCodes);
        return APIResponse.success("删除成功！");
    }

    @Override
    public APIResponse<String> updateMagicAgentUserToolByToolCode(MagicAgentUserTools vo) {
        magicAgentUserToolsMapper.updateByToolCode(vo);
        return APIResponse.success("更新成功!");
    }

    public boolean existsByUserIdAndToolName(String userId, String toolName) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MagicAgentUserTools::getUserId, userId)
               .eq(MagicAgentUserTools::getToolName, toolName);
        return count(wrapper) > 0;
    }

    @Override
    public PageInfo<MagicAgentUserTools> findPage(MagicAgentUserToolsVo magicAgentUserToolsVo) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();

        return PageInfo.page(this.page(new Page<>(magicAgentUserToolsVo.getPageNo(), magicAgentUserToolsVo.getPageSize()), wrapper));
    }

    @Override
    public PageInfo<MagicAgentUserToolsVo> findToolsPageByToolCodesAndUserId(List<String> toolCodes, String userId, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        // 通过toolCodes、userId查询
        wrapper.in(MagicAgentUserTools::getToolCode, toolCodes)
               .eq(MagicAgentUserTools::getUserId, userId);

        Page<MagicAgentUserTools> pageResult = this.page(new Page<>(pageNo, pageSize), wrapper);

        // 转换结果为MagicAgentUserToolsVo
        List<MagicAgentUserToolsVo> voList = pageResult.getRecords().stream()
            .map(this::convertToVo)
            .collect(Collectors.toList());

        // 手动构造PageInfo对象
        PageInfo<MagicAgentUserToolsVo> pageInfo = new PageInfo<>();
        pageInfo.setTotal(pageResult.getTotal());
        pageInfo.setCurrentPage(pageNo);
        pageInfo.setPageSize(pageSize);
        pageInfo.setTotalList(voList);

        return pageInfo;
    }

    @Override
    public PageInfo<MagicAgentUserToolsVo> findToolsPageByEntiyCodeAndUserId(
            String entityCode, 
            String userId, 
            Long pageNo, 
            Long pageSize,
            String toolName) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        // 通过toolCodes、userId查询
        wrapper.eq(MagicAgentUserTools::getEntityCode, entityCode)
               .eq(MagicAgentUserTools::getUserId, userId);

        // 如果 toolName 不为空，则添加模糊查询条件
        if (StrUtil.isNotEmpty(toolName)) {
            wrapper.eq(MagicAgentUserTools::getToolName, toolName);
        }

        Page<MagicAgentUserTools> pageResult = this.page(new Page<>(pageNo, pageSize), wrapper);

        // 转换结果为MagicAgentUserToolsVo
        List<MagicAgentUserToolsVo> voList = pageResult.getRecords().stream()
            .map(this::convertToVo)
            .collect(Collectors.toList());

        voList.addAll(getBuiltinTools());

        return PageUtils.getPageList(voList, pageNo, pageSize);
    }

    @Override
    public Boolean checkToolExistsByEntityCodeAndToolName(String entityCode, String toolName) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MagicAgentUserTools::getEntityCode, entityCode)
           .eq(MagicAgentUserTools::getToolName, toolName);
        return count(wrapper) > 0;
    }

    private List<MagicAgentUserToolsVo> getBuiltinTools() {
        String engineIp = ZkServiceDiscoveryImpl.engineIpSet.toArray(new String[0])[0];
        String url = "http://" + engineIp + ":7667/kunlun/tools/list";
        List<MagicAgentUserToolsVo> retList = new ArrayList<>();
        try {
            String respStr = HttpUtil.get(url);
            if (StrUtil.isNotEmpty(respStr)) {
                JSONObject respObj = JSON.parseObject(respStr);
                int code = respObj.getIntValue("code");
                if (code == 0) {
                    String dataStr = respObj.getString("data");
                    List<AiToolsDefinition> aiToolsDefinitions = JSON.parseArray(dataStr, AiToolsDefinition.class);
                    if (aiToolsDefinitions != null && !aiToolsDefinitions.isEmpty()) {
                        AiToolsDefinition aiToolsDefinition = aiToolsDefinitions.get(0);
                        for (ServiceImplementationDefinition service : aiToolsDefinition.getServiceImplementations()) {
                            MagicAgentUserToolsVo magicAgentUserTools = new MagicAgentUserToolsVo();
                            magicAgentUserTools.setToolCode(service.getCode());
                            magicAgentUserTools.setToolName(service.getName());
                            magicAgentUserTools.setToolDesc(service.getDescription());
                            magicAgentUserTools.setToolType("1");
                            retList.add(magicAgentUserTools);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
        return retList;
    }

    private MagicAgentUserToolsVo convertToVo(MagicAgentUserTools entity) {
        MagicAgentUserToolsVo vo = new MagicAgentUserToolsVo();
        // 复制基础字段
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setCreateTime(entity.getCreateTime());
        vo.setToolType(entity.getToolType());
        vo.setServiceType(entity.getServiceType());
        vo.setToolCode(entity.getToolCode());
        vo.setToolId(entity.getToolId());
        vo.setToolName(entity.getToolName());
        vo.setToolDesc(entity.getToolDesc());
        vo.setToolState(entity.getToolState());
        vo.setToolCategory(entity.getToolCategory());

        // 将toolParms转为List<Map>
        if (StrUtil.isNotEmpty(entity.getToolParms())) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                vo.setToolParmsList(objectMapper.readValue(entity.getToolParms(), new TypeReference<>() {}));
            } catch (Exception e) {
                log.error("Failed to parse toolParms: {}", entity.getToolParms(), e);
                vo.setToolParmsList(Collections.emptyList());
            }
        } else {
            vo.setToolParmsList(Collections.emptyList());
        }

        return vo;
    }
}