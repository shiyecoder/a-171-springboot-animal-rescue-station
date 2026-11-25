package com.rescue;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 流浪动物救助驿站管理系统 - 启动类
 * 
 * @author rescue
 */
@SpringBootApplication
@MapperScan("com.rescue.mapper")
public class RescueApplication {

    public static void main(String[] args) {
        SpringApplication.run(RescueApplication.class, args);
        System.out.println("============================================");
        System.out.println("  流浪动物救助驿站管理系统启动成功！");
        System.out.println("  后端地址: http://localhost:9090");
        System.out.println("============================================");
    }
}
