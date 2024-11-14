package com.zb.kl.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * Basic datasource params submitted to api, each datasource plugin should have implementation.
 */
@Data
public class DataSourceParamDTO implements Serializable {

    /**
     * 能力中心code
     */
    private String abilityCode;

    private Integer id;

    private String dbType;

    private String connectionParams;

}
