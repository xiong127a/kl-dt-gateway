package com.zb.kl;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(basePackages = {"com.zb.kl.mapper"})
@SpringBootApplication
public class KlDtGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(KlDtGatewayApplication.class, args);
        System.out.println("网关启动成功！！！！--------------");
    }

}
