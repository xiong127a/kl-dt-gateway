package com.zb.kl.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import com.zb.kl.model.entity.MagicAgentUserTools;
import com.zb.kl.model.vo.MagicAgentUserToolsVo;

import java.util.List;

/**
 * <p>
 * magic agent智能体工具集 服务类
 * </p>
 */
public interface IMagicAgentUserToolsService extends IService<MagicAgentUserTools> {

    APIResponse saveMagicAgentUserTool(MagicAgentUserTools magicAgentUserTools);

    List<MagicAgentUserTools> getMagicAgentUserToolsByIds(List<String> ids);

    void deleteMagicAgentUserToolsById(String id);

    APIResponse<String> updateMagicAgentUserToolByToolCode(MagicAgentUserTools vo);

    PageInfo<MagicAgentUserTools> findPage(MagicAgentUserToolsVo magicAgentUserToolsVo);

    PageInfo<MagicAgentUserToolsVo> findToolsPageByToolCodesAndUserId(List<String> toolCodes, String userId, Long pageNo, Long pageSize);

    PageInfo<MagicAgentUserToolsVo> findToolsPageByEntiyCodeAndUserId(
            String entityCode, 
            String userId, 
            Long pageNo, 
            Long pageSize,
            String toolName);

    APIResponse deleteMagicAgentUserToolsByToolCodes(List<String> toolCodes);

    /**
     * 校验工具是否存在
     * @param entityCode 实体code
     * @param toolName 工具名称
     * @return 是否存在
     */
    Boolean checkToolExistsByEntityCodeAndToolName(String entityCode, String toolName);

}