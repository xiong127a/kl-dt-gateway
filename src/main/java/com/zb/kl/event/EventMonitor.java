package com.zb.kl.event;

import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.Constant;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.Ignite;
import org.apache.ignite.IgniteEvents;
import org.apache.ignite.events.CacheEvent;
import org.apache.ignite.events.EventType;
import org.apache.ignite.lang.IgnitePredicate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Slf4j
@Component
public class EventMonitor {
    @Resource
    private Ignite ignite;

    //@PostConstruct
    private void monitorDSDefinitionCache() {
        IgniteEvents events = ignite.events();

        IgnitePredicate<CacheEvent> filter = evt -> {
            log.info("remote event: {} [key={}] [nodeAddress={}].", evt.name(), evt.key(), evt.eventNode().addresses());
            return Convert.toStr(evt.key()).startsWith(Constant.DIGITAL_SYSTEM);
        };

        // Subscribe to the cache events on all nodes where the cache is hosted.
        events.remoteListen((uuid, event) -> {
            log.info("");
            return true;
        }, filter, EventType.EVT_CACHE_OBJECT_PUT);

        // Subscribe to the cache events on all nodes where the cache is hosted.
        events.remoteListen((uuid, event) -> {
            log.info("");
            return true;
        }, filter, EventType.EVT_CACHE_OBJECT_REMOVED);
    }

}
