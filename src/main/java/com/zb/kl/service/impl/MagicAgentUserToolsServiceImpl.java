package com.zb.kl.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.common.APIResponse;
import com.zb.kl.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.model.entity.MagicAgentUserTools;
import com.zb.kl.service.IMagicAgentUserToolsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MagicAgentUserToolsServiceImpl extends ServiceImpl<MagicAgentUserToolsMapper, MagicAgentUserTools> implements IMagicAgentUserToolsService {

    private final MagicAgentUserToolsMapper magicAgentUserToolsMapper;

    @Override
    public void saveMagicAgentUserTool(MagicAgentUserTools magicAgentUserTools) {
        magicAgentUserTools.setId(UUID.randomUUID().toString());
        magicAgentUserTools.setCreateTime(java.time.LocalDateTime.now());
        magicAgentUserTools.setToolState("1");//新建时为启用
        save(magicAgentUserTools);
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
    public void updateToolState(String id, String toolState) {
        MagicAgentUserTools magicAgentUserTools = getById(id);
        if (magicAgentUserTools != null) {
            magicAgentUserTools.setToolState(toolState);
            updateById(magicAgentUserTools);
        }
    }

    @Override
    public List<MagicAgentUserTools> getMagicAgentUserToolsByToolCodesAndUserId(List<String> toolCodes, String userId) {
        return magicAgentUserToolsMapper.selectByToolCodesAndUserId(toolCodes, userId);
    }

    @Override
    public APIResponse<String> updateMagicAgentUserTool(MagicAgentUserTools vo) {
        magicAgentUserToolsMapper.updateById(vo);
        return APIResponse.success("更新成功!");
    }

}