package com.zb.kl.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.TwinEntityQuery;
import com.zb.kl.service.TwinEntityService;
import com.zb.kl.service.ZkServiceDiscoveryImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @date 2024/8/1 10:07
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Service
public class TwinEntityServiceImpl implements TwinEntityService {
    @Resource
    private ObjectMapper objectMapper;

    private static final Set<String> engineIpSet = ZkServiceDiscoveryImpl.engineIpSet;

    @Override
    public Object findPage(TwinEntityQuery twinEntityQuery) {
        String engineIp = engineIpSet.toArray(engineIpSet.toArray(new String[0]))[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/findPage";

        String response;
        try {
            response = HttpUtil.get(url, BeanUtil.beanToMap(twinEntityQuery));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }

        try {
            return objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Object deleteById(String id) {
        String engineIp = engineIpSet.toArray(engineIpSet.toArray(new String[0]))[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/deleteById?id=" + id;

        try {
            return HttpUtil.get(url);
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }

    @Override
    public Object countTwinEntity(List<String> arrangeTwinIdList) {
        String engineIp = engineIpSet.toArray(engineIpSet.toArray(new String[0]))[0];
        String url = "http://" + engineIp + ":7667/kunlun/instanceTwin/countTwinEntity";

        try {
            return HttpUtil.post(url,objectMapper.writeValueAsString(arrangeTwinIdList));
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);

            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
    }
}
