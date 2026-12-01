package org.example.miniwaf.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret:}") // 生产必须配置（openssl rand -base64 48）；留空则每次启动随机生成，重启后所有 token 失效
    private String secret;

    @Value("${jwt.expiration:1800000}") // 24小时=86400000 30分钟=1800000
    private Long expiration;

    private SecretKey signingKey;

    /**
     * 初始化密钥
     */
    private synchronized SecretKey getSigningKey() {
        if (signingKey == null) {
            if (secret != null && !secret.isEmpty()) {
                byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
                if (keyBytes.length < 32) {
                    // 弱密钥可被离线暴力破解，直接拒绝启动
                    throw new IllegalStateException(
                            "jwt.secret 强度不足：请配置至少 32 字节的随机密钥，例如 openssl rand -base64 48");
                }
                if (keyBytes.length < 64) {
                    // HS512 建议 64 字节密钥：不足部分重复拼接凑长度（仅满足长度要求，不提升熵）
                    StringBuilder sb = new StringBuilder(secret);
                    while (sb.toString().getBytes(StandardCharsets.UTF_8).length < 64) {
                        sb.append(secret);
                    }
                    keyBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
                }
                signingKey = Keys.hmacShaKeyFor(keyBytes);
            } else {
                // 未配置密钥：生成一次性随机密钥（保证无内置后门；重启后已有 token 全部失效）
                logger.warn("未配置 jwt.secret，已生成临时随机密钥，重启后所有登录态失效；生产环境请配置 jwt.secret");
                signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
            }
        }
        return signingKey;
    }

    /**
     * 生成JWT token
     */
    public String generateToken(String username, String role, Integer userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role);
        claims.put("roles", role == null ? new String[]{} : new String[]{ role });
        claims.put("userId", userId);
        return createToken(claims, username);
    }

    /**
     * 创建token
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    // ----------------- 以下方法不变 -----------------

    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    public Integer getUserIdFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        return claims.get("userId", Integer.class);
    }

    public String getRoleFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        return claims.get("role", String.class);
    }

    public String[] getRolesFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        Object r = claims.get("roles");
        if (r instanceof List) {
            List<?> list = (List<?>) r;
            return list.stream().map(String::valueOf).toArray(String[]::new);
        }
        if (r instanceof String[]) return (String[]) r;
        if (r instanceof String) return new String[]{ (String) r };
        return new String[0];
    }

    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    public <T> T getClaimFromToken(String token, ClaimsResolver<T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.resolve(claims);
    }

    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            throw new RuntimeException("Invalid JWT token", e);
        }
    }

    public Boolean isTokenExpired(String token) {
        try {
            final Date expiration = getExpirationDateFromToken(token);
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public Boolean validateToken(String token, String username) {
        try {
            final String tokenUsername = getUsernameFromToken(token);
            return (username.equals(tokenUsername) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }

    public Boolean validateToken(String token) {
        try {
            getAllClaimsFromToken(token);
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public String refreshToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            Integer userId = claims.get("userId", Integer.class);
            return generateToken(username, role, userId);
        } catch (Exception e) {
            throw new RuntimeException("Cannot refresh token", e);
        }
    }

    @FunctionalInterface
    public interface ClaimsResolver<T> {
        T resolve(Claims claims);
    }
}
