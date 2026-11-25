package com.animal;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 流浪动物救助驿站管理系统 - 启动类
 */
@SpringBootApplication
@MapperScan("com.animal.mapper")
public class AnimalRescueApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnimalRescueApplication.class, args);
    }
}
