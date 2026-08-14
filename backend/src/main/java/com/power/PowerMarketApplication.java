package com.power;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.power.mapper")
@EnableScheduling
public class PowerMarketApplication {
    public static void main(String[] args) {
        SpringApplication.run(PowerMarketApplication.class, args);
    }
}
