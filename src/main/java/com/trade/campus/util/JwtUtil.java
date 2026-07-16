package com.trade.campus.util;

import com.trade.campus.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;

/**
 * JWT 工具类 —— 负责令牌的生成和验证
 *
 * JWT 结构（三个部分，用 . 分隔）：
 *   header.payload.signature
 *
 * 流程：
 *   登录成功 → 后端生成 JWT → 返回给前端
 *   前端每次请求 → Authorization 头里带上 JWT → 后端验证 JWT → 放行
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expireMs;

    public JwtUtil(JwtProperties jwtProperties) {
        byte[] keyBytes = Base64.getEncoder().encode(jwtProperties.getSecret().getBytes());
        this.secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        this.expireMs = jwtProperties.getExpire();
    }

    // ===== BCrypt 密码加密（纯工具方法，保持静态）=====

    /** 加密密码（注册时调用） */
    public static String encryptPassword(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /** 验证密码（登录时调用） */
    public static boolean checkPassword(String rawPassword, String encryptedPassword) {
        return BCrypt.checkpw(rawPassword, encryptedPassword);
    }

    // ===== JWT 令牌（实例方法，从配置读取密钥）=====

    /** 生成令牌 */
    public String generateToken(Long userId, String username) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expireMs))
                .signWith(secretKey)
                .compact();
    }

    /** 从令牌中提取用户 ID */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.getSubject());
    }

    /** 验证令牌是否有效 */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
