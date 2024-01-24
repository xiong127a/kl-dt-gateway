package com.zb.kl.service;

import com.zb.kl.common.IpMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 轮询
 */
@Slf4j
@Service
public class RoundRobinService {

    //请求计数
    private static Integer pos = 0;

    /**
     * 轮询法获取服务器IP
     * @return
     */
    public String getServerIP(String key) {
        //最终调用的服务器IP
        String serverIP = null;
        try {
            Map<String, Integer> serverMap = new HashMap<String, Integer>();
            //通过孪生体id获取服务器列表
            serverMap.putAll(IpMap.twinServerMap.get(key));

            //获取Ip地址List
            Set<String> keySet = serverMap.keySet();
            ArrayList<String> keyList = new ArrayList<String>();
            keyList.addAll(keySet);

            synchronized (pos)
            {
                //循环完所有IP列表后重置计数
                if (pos >= keySet.size()) {
                    pos = 0;
                }
                serverIP = keyList.get(pos);
                pos ++;
            }

        } catch (Exception e) {
            log.error("getServerIP异常,e={}", e);
        }
        return serverIP;
    }
}
