package com.zb.kl.service.impl;

import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.service.CommonService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @date 2024/11/8 11:23
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Service
public class CommonServiceImpl implements CommonService {
    @Override
    public List<String> getAllDataType(Integer type) {
        return Arrays.stream(DataType.values())
                .filter(dataType -> !Arrays.asList(DataType.ASPECT, DataType.DATASCHEMANAME).contains(dataType))
                .map(DataType::friendlyName)
                .collect(Collectors.toList());
    }
}
