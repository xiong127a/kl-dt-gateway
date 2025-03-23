package com.zb.kl.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.model.entity.MagicAgentUserTools;
import com.zb.kl.model.vo.MagicAgentUserToolsVo;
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
    public APIResponse saveMagicAgentUserTool(MagicAgentUserTools magicAgentUserTools) {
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

    @Override
    public PageInfo<MagicAgentUserTools> findPage(MagicAgentUserToolsVo magicAgentUserToolsVo) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();

        return PageInfo.page(this.page(new Page<>(magicAgentUserToolsVo.getPageNo(), magicAgentUserToolsVo.getPageSize()), wrapper));
    }

    @Override
    public PageInfo<MagicAgentUserTools> findToolsPageByToolCodesAndUserId(List<String> toolCodes, String userId, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        //通过toolCodes、userId查询
        wrapper.in(MagicAgentUserTools::getToolCode, toolCodes)
                .eq(MagicAgentUserTools::getUserId, userId);
        return PageInfo.page(this.page(new Page<>(pageNo, pageSize), wrapper));
    }

}