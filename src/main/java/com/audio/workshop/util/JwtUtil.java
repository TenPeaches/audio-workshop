package com.audio.workshop.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {
    
    @Value("${audio.workshop.jwt.secret}") // 从配置文件中获取JWT密钥
    private String secret;
    
    @Value("${audio.workshop.jwt.expiration}") // 从配置文件中获取JWT过期时间
    private Long expiration;
    
    /**
     * 生成Token
     */
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        return createToken(claims);
    }
    
    /**
     * 创建Token
     */
    private String createToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        
        SecretKey key = getSecretKey();
        
        return Jwts.builder()
                .claims(claims) // 包含自定义的Claims，如用户ID和用户名
                .issuedAt(now) // 生成时间
                .expiration(expiryDate) // 过期时间
                .signWith(key) // 签名，使用密钥进行加密
                .compact(); // 生成Token字符串，包含Claims、签名和过期时间等信息
    }
    
    /**
     * 获取安全的密钥
     */
    private SecretKey getSecretKey() {
        // 确保密钥长度至少为256位（32字节）
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // 如果密钥太短，进行填充
            byte[] paddedKey = new byte[32];
            // 复制密钥到新数组，确保长度为32字节
            System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
            keyBytes = paddedKey;
        }
        return Keys.hmacShaKeyFor(keyBytes); // 生成HMAC-SHA256密钥
    }
    
    /**
     * 从Token中获取Claims
     */
    public Claims getClaimsFromToken(String token) {
        try {
            SecretKey key = getSecretKey();
            return Jwts.parser() //使用JWT解析器解析Token，验证签名
                    .verifyWith(key) // 验证签名，使用密钥进行解密
                    .build() // 构建解析器
                    .parseSignedClaims(token) // 解析Token，获取Claims和签名
                    .getPayload(); // 获取Claims，包含用户ID和用户名
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 从Token中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return Long.valueOf(claims.get("userId").toString()); //使用 Long.valueOf() 方法将字符串转换为Long类型
        }
        return null;
    }
    
    /**
     * 从Token中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            return claims.get("username").toString();
        }
        return null;
    }
    
    /**
     * 验证Token是否有效
     */
    public Boolean validateToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null && !isTokenExpired(claims);
    }
    
    /**
     * 判断Token是否过期
     */
    private Boolean isTokenExpired(Claims claims) {
        Date expiration = claims.getExpiration(); // 获取过期时间
        return expiration.before(new Date()); // 检查过期时间是否已过期
    }
}