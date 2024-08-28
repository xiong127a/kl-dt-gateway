package com.zb.kl.enums;

import com.zb.kl.common.Const;
import com.zb.kl.service.EngineMethodRoundRobinService;
import com.zb.kl.service.LoadService;
import com.zb.kl.service.ResourceServiceRoundRobinService;
import com.zb.kl.service.TwinServiceRoundRobinService;
import com.zb.kl.util.ApplicationContextBeanUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 负载策略
 * key为MsgType,value为处理类
 * @description
 */
@AllArgsConstructor
@Getter
public enum LoadStrategyEnum {

    /**
     * 轮询策略
     */
    ROUNDROBIN(Const.TWIN_SERVICE_ROUND_ROBIN, ApplicationContextBeanUtil.getBean(TwinServiceRoundRobinService.class)),

    /**
     * 资源服务轮询策略
     */
    RESOURCE_SERVICE_ROUNDROBIN(Const.RESOURCES_SERVICE_ROUND_ROBIN, ApplicationContextBeanUtil.getBean(ResourceServiceRoundRobinService.class)),

    /**
     * engine普通方法调用罗伯特
     */
    ENGINE_METHOD_ROUNDROBIN(Const.ENGINE_METHOD_ROUND_ROBIN, ApplicationContextBeanUtil.getBean(EngineMethodRoundRobinService.class))

    ;

    /**
     * 通过对象名称获取处理类
     * @param type
     * @return
     */
    public static LoadService getByType(String type){
        for (LoadStrategyEnum value : LoadStrategyEnum.values()) {
            if(value.getType().equals(type)){
                return value.getLoadService();
            }
        }
        //未命中时
        return null;
    }

    private final String type;

    private final LoadService loadService;
}
