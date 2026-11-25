package com.fruitsales;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 水果蔬菜销售管理系统 - 主启动类
 * 使用Spring Boot框架构建后端服务
 */
@SpringBootApplication
@MapperScan("com.fruitsales.mapper")
@EnableScheduling
public class FruitSalesApplication {

    public static void main(String[] args) {
        SpringApplication.run(FruitSalesApplication.class, args);
    }
}
