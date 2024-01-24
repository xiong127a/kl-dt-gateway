package com.zb.kl.common;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * IP列表
 */
public class IpMap
{
    //<孪生体id, <服务器IP, 权重>>
    public static Map<String, HashMap<String, Integer>> twinServerMap = new ConcurrentHashMap<>();

    //测试数据
    /*static
    {
        //TODO 目前权重全相同，后面再加权重逻辑
        HashMap<String, Integer> IpMap = new HashMap<>();
        IpMap.put("192.168.1.101", 1);
        IpMap.put("192.168.1.102", 1);
        IpMap.put("192.168.1.103", 1);
        twinServerMap.put("1001", IpMap);
        twinServerMap.put("1002", IpMap);
        twinServerMap.put("1003", IpMap);
    }*/

}
