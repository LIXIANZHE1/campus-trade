package com.trade.campus;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园二手交易平台 —— 启动类
 */
@SpringBootApplication
@MapperScan("com.trade.campus.mapper")
public class CampusTradeApplication {

    private static final Logger log = LoggerFactory.getLogger(CampusTradeApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(CampusTradeApplication.class, args);
        log.info("========================================");
        log.info("  校园二手交易平台 启动成功！");
        log.info("  后端接口: http://localhost:8080");
        log.info("  API 文档: http://localhost:8080/doc.html");
        log.info("========================================");
    }
}
