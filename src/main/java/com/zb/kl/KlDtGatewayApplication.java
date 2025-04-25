package com.zb.kl;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(basePackages = {"com.zb.kl.mapper"})
@SpringBootApplication(scanBasePackages = {"com.zb.kl.*","com.appleyk.core","com.orcadt.iot"})
public class KlDtGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(KlDtGatewayApplication.class, args);
    }

}
