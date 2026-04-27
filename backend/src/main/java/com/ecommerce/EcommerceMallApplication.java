package com.ecommerce;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.ecommerce.mapper")
public class EcommerceMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceMallApplication.class, args);
    }
}
