package com.animal.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT工具类
 * 用于生成和验证JWT令牌，实现用户认证
 */
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 生成JWT令牌
     * @param userId 用户ID
     * @param username 用户名
     * @param roleKey 角色标识
     * @return JWT令牌字符串
     */
    public String generateToken(Long userId, String username, String roleKey) {
        return JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withClaim("roleKey", roleKey)
                .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
                .sign(Algorithm.HMAC256(secret));
    }

    /**
     * 解析JWT令牌
     * @param token JWT令牌字符串
     * @return 解码后的JWT对象
     */
    public DecodedJWT parseToken(String token) {
        return JWT.require(Algorithm.HMAC256(secret))
                .build()
                .verify(token);
    }

    /**
     * 从令牌中获取用户ID
     */
    public Long getUserId(String token) {
        return parseToken(token).getClaim("userId").asLong();
    }

    /**
     * 从令牌中获取用户名
     */
    public String getUsername(String token) {
        return parseToken(token).getClaim("username").asString();
    }

    /**
     * 从令牌中获取角色标识
     */
    public String getRoleKey(String token) {
        return parseToken(token).getClaim("roleKey").asString();
    }
}
