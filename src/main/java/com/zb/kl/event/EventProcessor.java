package com.zb.kl.event;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.model.dto.event.DtEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EventProcessor {

    /**
     * 处理事件
     * @return
     */
    public APIResponse<String> processEvent(DtEvent dtEvent) throws Exception {

        if (null == dtEvent) {
            return APIResponse.failure(-1, "事件为空");
        }
        /**
         * dtEvent：{"eventCode":"EVENT_zdysj1","eventData":{"fieldCount":1,"schema":{"subscriptions":[],"code":"","serviceImplementations":[],"description":"","updateTime":"2025-08-08T16:39:16.205","modelType":"DataSchema","services":[],"entityReferences":{"references":[],"lineages":[]},"llmType":"NOTHING","createTime":"2025-08-08T16:39:16.205","name":"","fields":[{"code":"name","createTime":"2025-08-08T16:39:16.205","dataType":"String","name":"姓名","description":"姓名","updateTime":"2025-08-08T16:39:16.205","extraInfos":{"defaultValue":""},"order":0}],"events":[],"properties":[]},"firstRow":{"name":{"stringValue":"李四55","serializedValue":"李四55","dataType":"STRING","value":"李四55"}},"data":[{"name":{"stringValue":"李四55","serializedValue":"李四55","dataType":"STRING","value":"李四55"}}],"lastRow":{"name":{"stringValue":"李四55","serializedValue":"李四55","dataType":"STRING","value":"李四55"}},"length":1,"rowCount":1,"empty":false},"triggerCode":"DT_event_sub","payload":{"eventCode":{"stringValue":"EVENT_zdysj1","serializedValue":"EVENT_zdysj1","dataType":"STRING","value":"EVENT_zdysj1"},"abilityCode":{"stringValue":"12416551122720","serializedValue":"12416551122720","dataType":"STRING","value":"12416551122720"},"eventTime":{"stringValue":"1754648575158","serializedValue":1754648575158,"dataType":"TIMESTAMP","value":1754648575158},"sourceEntityCode":{"stringValue":"ENTITY_zxdystcs","serializedValue":"ENTITY_zxdystcs","dataType":"STRING","value":"ENTITY_zxdystcs"},"eventData":{"stringValue":"{\"schema\":[{\"code\":\"name\",\"dataType\":\"String\",\"name\":\"姓名\",\"description\":\"姓名\",\"ordinal\":0,\"extraInfos\":{\"defaultValue\":\"\"}}],\"data\":[{\"name\":\"李四55\"}]}","serializedValue":"{\"schema\":[{\"code\":\"name\",\"dataType\":\"String\",\"name\":\"姓名\",\"description\":\"姓名\",\"ordinal\":0,\"extraInfos\":{\"defaultValue\":\"\"}}],\"data\":[{\"name\":\"李四55\"}]}","dataType":"DATASET","value":{"fieldCount":1,"schema":{"subscriptions":[],"code":"","serviceImplementations":[],"description":"","updateTime":"2025-08-08T16:39:16.205","modelType":"DataSchema","services":[],"entityReferences":{"references":[],"lineages":[]},"llmType":"NOTHING","createTime":"2025-08-08T16:39:16.205","name":"","fields":[{"code":"name","createTime":"2025-08-08T16:39:16.205","dataType":"String","name":"姓名","description":"姓名","updateTime":"2025-08-08T16:39:16.205","extraInfos":{"defaultValue":""},"order":0}],"events":[],"properties":[]},"firstRow":{"name":{"stringValue":"李四55","serializedValue":"李四55","dataType":"STRING","value":"李四55"}},"data":[{"name":{"stringValue":"李四55","serializedValue":"李四55","dataType":"STRING","value":"李四55"}}],"lastRow":{"name":{"stringValue":"李四55","serializedValue":"李四55","dataType":"STRING","value":"李四55"}},"length":1,"rowCount":1,"empty":false}},"entityType":{"stringValue":"DigitalTwin","serializedValue":"DigitalTwin","dataType":"STRING","value":"DigitalTwin"}},"sourceType":"DigitalTwin","abilityCode":"12416551122720","eventTime":1754648575158,"sourceEntityCode":"ENTITY_zxdystcs","topic":"DT_event_sub#EVENT_zdysj1","triggerEntityCode":"ENTITY_zxdystcs"}
         * dtEvent.serialize：{"eventCode":"EVENT_zdysj1","eventData":{"schema":[{"code":"name","dataType":"String","name":"姓名","description":"姓名","ordinal":0,"extraInfos":{"defaultValue":""}}],"data":[{"name":"李四55"}]},"sourceType":"DigitalTwin","abilityCode":"12416551122720","eventTime":"2025-08-09 15:04:23","sourceEntityCode":"ENTITY_zxdystcs"}}
         */
        log.info("接收到的消息：{}}", JSON.toJSON(dtEvent.serialize()));













//        EventRouter eventRouter = EventRouter.getInstance();
        /*final List<DigitalTwinEntity> twinEntities = digitalTwinEntityMapper.listTwinEntitiesByTwinCode(getCode());
        //同一本体，多个订阅对应同一事件
        List<SubscriptionDefinition> subscriptionDefinitions = eventCodeSubscriptionsCollection.get(dtEvent.getTriggerCode() + "#" + dtEvent.getEventCode());
        for (SubscriptionDefinition subDef : subscriptionDefinitions) {
            //1. 递归订阅者实体集合， 调用订阅处理器
            SubscriptionDefinition.Subscriber subscriber = subDef.getSubscriber();

            List<DigitalTwinEntity> executeTwinEntities = new ArrayList<>();
            if ("STATIC".equals(subscriber.getEntitySetType())) {
                executeTwinEntities = twinEntities.stream()
                        .filter(digitalTwinEntity -> subscriber.getEntitySet().contains(digitalTwinEntity.getEntityCode()))
                        .toList();
            }

            //2. 事件源实体是否存在于triggerEntitySet
            SubscriptionDefinition.Trigger trigger = subDef.getTrigger();


            if ("ALL".equals(trigger.getEntitySetType())) {

                executeSubscription(dtEvent, subDef, executeTwinEntities);

            } else if ("STATIC".equals(trigger.getEntitySetType())) {

                if (!trigger.getEntitySet().contains(dtEvent.getTriggerEntityCode())) {
                    log.warn("Subscription triggerEntitySet[triggerEntitySet={}] not contain " +
                                    "dtEvent triggerEntityCode[triggerEntityCode={}]. Ignore it.",
                            trigger.getEntitySet(), dtEvent.getTriggerEntityCode());

                    continue;
                }

                executeSubscription(dtEvent, subDef, executeTwinEntities);
            }
        }

        log.info("Process Event completed.");*/
        return null;
    }

}