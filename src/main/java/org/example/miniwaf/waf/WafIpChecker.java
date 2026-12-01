package org.example.miniwaf.waf;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;


@Component
public class WafIpChecker {

    private final StringRedisTemplate redisTemplate;

    private static final String CACHE_PREFIX = "waf:ip:"; // waf:ip:black:1 或 waf:ip:white:0

    public WafIpChecker(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isBlocked(String ip, int siteId) {
        return redisTemplate.hasKey(generateCacheKey("black", siteId, ip)) ||
                redisTemplate.hasKey(generateCacheKey("black", 0, ip));
    }

    public boolean isWhitelisted(String ip, int siteId) {
        return redisTemplate.hasKey(generateCacheKey("white", siteId, ip)) ||
                redisTemplate.hasKey(generateCacheKey("white", 0, ip));
    }

    /**
     * CC 攻击判定。
     * 语义：固定时间窗口内（自窗口首个请求起 ccWindow 秒）请求计数超过 ccThreshold
     * 即判定为 CC 攻击，并封禁 ccWindow 秒（独立的 cc:block key，到期自动解封）。
     * 计数使用 HINCRBY 原子递增，避免并发请求读-改-写绕过阈值。
     */
    public boolean isCcAttack(Integer siteId, String ip, int ccThreshold, int ccTimeWindowSeconds) {
        // 参数防护：窗口非法时回退默认值；阈值非法不启用判定，避免误封全站
        if (ccTimeWindowSeconds <= 0) {
            ccTimeWindowSeconds = 60;
        }
        if (ccThreshold <= 0) {
            return false;
        }

        String key = "cc:ip:" + siteId + ":" + ip;
        String blockKey = "cc:block:" + siteId + ":" + ip;

        // 已在封禁期内，直接拦截
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blockKey))) {
            return true;
        }

        long now = System.currentTimeMillis();

        // 原子递增计数
        Long incremented = redisTemplate.opsForHash().increment(key, "count", 1);
        long count = incremented == null ? 1L : incremented;
        if (count == 1L) {
            // 窗口内首个请求：记录窗口起点并设置 TTL（仅首设，窗口固定）
            redisTemplate.opsForHash().put(key, "firstRequest", String.valueOf(now));
            redisTemplate.expire(key, ccTimeWindowSeconds, TimeUnit.SECONDS);
        }
        redisTemplate.opsForHash().put(key, "lastRequest", String.valueOf(now));

        // 超过阈值判定为CC攻击：写独立封禁 key（TTL = ccWindow 秒，到期自动解封）
        if (count > ccThreshold) {
            long blockDurationMs = ccTimeWindowSeconds * 1000L;
            redisTemplate.opsForValue().set(blockKey, String.valueOf(now + blockDurationMs),
                    ccTimeWindowSeconds, TimeUnit.SECONDS);
            // blockedUntil 仅用于管理端展示/入库
            redisTemplate.opsForHash().put(key, "blockedUntil", String.valueOf(now + blockDurationMs));
            return true;
        }

        return false;
    }

    private String generateCacheKey(String type, int siteId, String ip) {
        return CACHE_PREFIX + type + ":" + siteId + ":" + ip;
    }
}
