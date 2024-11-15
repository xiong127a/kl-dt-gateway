package com.zb.kl.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.service.CommonService;
import com.zb.kl.service.GatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @date 2024/11/8 11:23
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@RequiredArgsConstructor
@Service
public class CommonServiceImpl implements CommonService {
    private final GatewayService gatewayService;

    private final ObjectMapper objectMapper;

    @Override
    public List<String> getAllDataType(Integer type) {
        return Arrays.stream(DataType.values())
                .filter(dataType -> !Arrays.asList(DataType.ASPECT,
                        DataType.DATASCHEMANAME,
                        DataType.ENUM,
                        DataType.ENUM_ARRAY,
                        DataType.POINT,
                        DataType.LINESTRING,
                        DataType.POLYGON,
                        DataType.GEOMETRY).contains(dataType))
                .map(DataType::friendlyName)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> validateStrict(String script) {
        Map<String, Object> params = new HashMap<>();
        params.put("script", script);
        APIResponse response = gatewayService.executeResources("ScriptValidate", "validate", params);

        if (!ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            throw new RuntimeException(response.getMsg());
        }

        Map<String, Object> result = objectMapper.convertValue(response.getData(), new TypeReference<>() {
        });

        return ((List<Map<String, Object>>) result.get("data")).get(0);
    }
}
