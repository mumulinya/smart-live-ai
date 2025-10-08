package com.smartLive.ai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@MapperScan("com.smartLive.ai.mapper")
@SpringBootApplication
@EnableFeignClients(basePackages = "com.smartLive.ai.feign")
public class SmartLiveAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartLiveAiApplication.class, args);
    }

}
