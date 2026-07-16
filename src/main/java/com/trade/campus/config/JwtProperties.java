package com.trade.campus.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT 配置属性 —— 从 application.yml 读取
 *
 * 对应配置：
 *   jwt:
 *     secret: xxx
 *     expire: 604800000  (7 天)
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** JWT 签名密钥 */
    private String secret;

    /** 过期时间（毫秒） */
    private long expire;
}
