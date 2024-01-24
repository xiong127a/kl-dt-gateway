package com.zb.kl.common;

import java.util.HashMap;

/**
 * IP列表
 */
public class IpMap
{
    // 待路由的Ip列表，Key代表Ip，Value代表该Ip的权重
    public static HashMap<String, Integer> serverWeightMap = new HashMap<String, Integer>();

    static
    {
        //TODO 目前权重全相同，后面再加权重逻辑
        serverWeightMap.put("192.168.1.101", 1);
        serverWeightMap.put("192.168.1.102", 1);
        serverWeightMap.put("192.168.1.103", 1);
        serverWeightMap.put("192.168.1.104", 1);
        serverWeightMap.put("192.168.1.105", 1);
        serverWeightMap.put("192.168.1.106", 1);
    }
}
