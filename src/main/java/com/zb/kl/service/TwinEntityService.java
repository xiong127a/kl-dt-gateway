package com.zb.kl.service;

import com.zb.kl.kldtcommons.entity.TwinEntityQuery;

import java.util.List;

/**
 * @date 2024/8/1 10:07
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface TwinEntityService {
    Object findPage(TwinEntityQuery twinEntityQuery);

    Object deleteById(String id);

    Object countTwinEntity(List<String> arrangeTwinIdList);
}
