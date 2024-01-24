package com.zb.kl.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zb.kl.mapper.DigitalTwinGatewayConfigMapper;
import com.zb.kl.model.entity.DigitalTwinGatewayConfig;
import com.zb.kl.service.DigitalTwinGatewayConfigService;
import org.springframework.stereotype.Service;

/**
* @description 针对表【digital_twin_gateway_config(孪生体关系的表)】的数据库操作Service实现
*/
@Service
public class DigitalTwinGatewayConfigServiceImpl extends ServiceImpl<DigitalTwinGatewayConfigMapper, DigitalTwinGatewayConfig>
implements DigitalTwinGatewayConfigService{

}
