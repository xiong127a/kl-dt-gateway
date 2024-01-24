package com.zb.kl.service;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.common.IpMap;
import com.zb.kl.mapper.DigitalTwinGatewayConfigMapper;
import com.zb.kl.model.entity.DigitalTwinGatewayConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 初始化
 */
@Slf4j
@Component
public class InitService {

    @Resource
    private DigitalTwinGatewayConfigMapper digitalTwinGatewayConfigMapper;

    @PostConstruct
    public void init() {
        this.intIpAddress();
    }

    /**
     * 初始化孪生体服务器列表
     */
    private void intIpAddress() {
        log.info("开始加载最新IP列表,intIpAddress---------START");
        LambdaQueryWrapper<DigitalTwinGatewayConfig> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(DigitalTwinGatewayConfig::getDtState, 1);
        List<DigitalTwinGatewayConfig> digitalTwinGatewayConfigList = digitalTwinGatewayConfigMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(digitalTwinGatewayConfigList)){
            return;
        }
        //从数据库中查最新孪生体IP列表,flowId+twinId为唯一主键
        Map<String, List<DigitalTwinGatewayConfig>> twinServerMapDB = digitalTwinGatewayConfigList.stream().collect(
                Collectors.groupingBy(config -> config.getFlowId() + config.getTwinId()));
        Map<String, HashMap<String, Integer>> twinServerMap = IpMap.twinServerMap;
        //将Map中旧数据删除
        twinServerMap.clear();
        for (Map.Entry<String, List<DigitalTwinGatewayConfig>> twinIdEntry : twinServerMapDB.entrySet()) {
            HashMap<String, Integer> IpMap = new HashMap<>();
            for (DigitalTwinGatewayConfig digitalTwinGatewayConfig : twinIdEntry.getValue()) {
                IpMap.put(digitalTwinGatewayConfig.getServerIp(), digitalTwinGatewayConfig.getWeight());
            }
            twinServerMap.put(twinIdEntry.getKey(), IpMap);
        }

        log.info("加载最新IP列表完成,twinServerMap={}", JSON.toJSON(twinServerMap));
    }

}
