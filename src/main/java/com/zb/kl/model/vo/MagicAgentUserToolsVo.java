package com.zb.kl.model.vo;

import com.zb.kl.model.entity.MagicAgentUserTools;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.util.List;
import java.util.Map;

/**
 * magic agent工具
 */
@Data
@ApiModel(value = "magic agent工具", description = "magic agent工具")
public class MagicAgentUserToolsVo extends MagicAgentUserTools {
    @Serial
    private static final long serialVersionUID = 6290261401371767659L;

    @ApiModelProperty(value = "当前页数", example = "1")
    private Long pageNo;

    @ApiModelProperty(value = "每页显示条数", example = "10")
    private Long pageSize;

    @ApiModelProperty("工具参数")
    private List<Map<String, Object>> toolParmsList;

}