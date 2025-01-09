package com.zb.kl.service.impl;

import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.common.Const;
import com.zb.kl.enums.LoadStrategyEnum;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.model.entity.EntityStartMix;
import com.zb.kl.service.LoadService;
import com.zb.kl.service.TwinEntityMixService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @date 2024/12/25 17:05
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@RequiredArgsConstructor
@Slf4j
@Service
public class TwinEntityMixServiceImpl implements TwinEntityMixService {
    private final ObjectMapper objectMapper;

    @Override
    public EntityStartMix buildWaitMixEntity(String primaryEntityCode, String secondaryEntityCode) throws Exception {
        //轮询获取服务器IP
        LoadService loadService = LoadStrategyEnum.getByType(Const.ENGINE_METHOD_ROUND_ROBIN);
        String serverIP = loadService.getEngineMethodServerIP(null);

        String requestUrl = String.format("http://%s:7667/kunlun/entityMix/buildWaitMixEntity?primaryEntityCode=%s&secondaryEntityCode=%s",
                serverIP, primaryEntityCode, secondaryEntityCode);

        String responseStr = HttpUtil.get(requestUrl);

        Map<String, Object> responseMap = objectMapper.readValue(responseStr, new TypeReference<>() {
        });

        if (Response.COMMON_SUCCESS != Integer.parseInt(responseMap.get("code").toString())) {
            log.error("组织待融合实体失败,失败原因[{}]", responseMap.get("message"));

            throw CommonException.error(String.format("组织待融合实体失败,失败原因[%s]", responseMap.get("message")));
        }

        EntityStartMix entityStartMix = objectMapper.convertValue(responseMap.get("data"), EntityStartMix.class);
        Map<String, Object> propInfo = entityStartMix.getPropInfo();
        List<Map<String, Object>> propDataList = (List<Map<String, Object>>) propInfo.get("data");
        Map<String, Object> entityPropData = propDataList.get(0);
        if (!entityPropData.isEmpty()) {

            for (Map.Entry<String, Object> entityPropDataEntry : entityPropData.entrySet()) {
                Map<String, Object> formatData = objectMapper.readValue(entityPropDataEntry.getValue().toString(), new TypeReference<Map<String, Object>>() {
                });

                entityPropDataEntry.setValue(formatData);
            }
        }

        return entityStartMix;
    }
}
