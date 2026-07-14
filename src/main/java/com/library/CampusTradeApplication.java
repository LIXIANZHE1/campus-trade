package com.library;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园二手交易平台 —— 启动类
 */
@SpringBootApplication
@MapperScan("com.library.mapper")
public class CampusTradeApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusTradeApplication.class, args);
        System.out.println("========================================");
        System.out.println("  校园二手交易平台 启动成功！");
        System.out.println("  后端接口: http://localhost:8080");
        System.out.println("  前端页面: http://localhost:8080/index.html");
        System.out.println("========================================");
    }
}
