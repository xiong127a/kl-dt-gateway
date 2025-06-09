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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    private final Pattern pattern = Pattern.compile(".+#(\\d+)#(\\d+).");

    @Override
    public List<String> getAllDataType(Integer type) {
        return Arrays.stream(DataType.values())
                .filter(dataType -> !Arrays.asList(DataType.ASPECT,
                        DataType.DATASCHEMANAME,
                        DataType.POINT,
                        DataType.LINESTRING,
                        DataType.POLYGON,
                        DataType.GEOMETRY,
                        DataType.ENUM,
                        DataType.ENUM_ARRAY,
                        DataType.APIRESPONSE,
                        DataType.MAP,
                        DataType.CALL_TOOL_RESULT,
                        DataType.LIST_TOOLS_RESULT,
                        DataType.MONO
                ).contains(dataType))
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

        Map<String, Object> data = ((List<Map<String, Object>>) result.get("data")).get(0);

        Object status = data.get("status");
        if (!Boolean.parseBoolean(String.valueOf(status))) {
            //处理message 消息
            Object messageObj = data.get("message");
            if (null != messageObj) {

                Matcher matcher = pattern.matcher(messageObj.toString());
                if (matcher.matches()) {
                    String line = matcher.group(1);
                    String offset = matcher.group(2);

                    // message信息带上，给出的提示更加明确
//                    data.remove("message");
                    data.put("line", Integer.parseInt(line));
                    data.put("offset", Integer.parseInt(offset));
                }
            }
        }

        return data;
    }
}
