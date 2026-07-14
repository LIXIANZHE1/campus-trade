package com.library.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.mindrot.jbcrypt.BCrypt;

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
public class JwtUtil {

    // 密钥（生产环境应该放在配置文件中，不能硬编码）
    private static final String SECRET = "library-management-secret-key-2024-this-is-a-long-enough-key!!";

    // 过期时间：7 天
    private static final long EXPIRE_MS = 7 * 24 * 60 * 60 * 1000L;

    private static SecretKey getSecretKey() {
        byte[] keyBytes = Base64.getEncoder().encode(SECRET.getBytes());
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    // ===== BCrypt 密码加密 =====

    /** 加密密码（注册时调用） */
    public static String encryptPassword(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /** 验证密码（登录时调用） */
    public static boolean checkPassword(String rawPassword, String encryptedPassword) {
        return BCrypt.checkpw(rawPassword, encryptedPassword);
    }

    // ===== JWT 令牌 =====

    /** 生成令牌 */
    public static String generateToken(Long userId, String username) {
        return Jwts.builder()
                .subject(String.valueOf(userId))       // 存用户 ID
                .claim("username", username)           // 额外信息：用户名
                .issuedAt(new Date())                  // 签发时间
                .expiration(new Date(System.currentTimeMillis() + EXPIRE_MS)) // 过期时间
                .signWith(getSecretKey())              // 签名
                .compact();
    }

    /** 从令牌中提取用户 ID */
    public static Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.getSubject());
    }

    /** 验证令牌是否有效 */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
