package com.zb.kl.model.vo;

import com.zb.kl.kldtcommons.enums.DataTypeEnum;
import com.zb.kl.kldtcommons.enums.DirectEnum;
import lombok.*;

import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/16 9:18
 * @description: 属性 vo
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PropertyVo implements Serializable {

    private static final long serialVersionUID = -4798036829717921872L;

    private String prop;

    private String value;

    private DirectEnum direct;

    private DataTypeEnum type;

}
