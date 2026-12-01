package org.example.miniwaf.service.impl;

import org.example.miniwaf.model.entity.WafIp;
import org.example.miniwaf.mapper.WafIpMapper;
import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.example.miniwaf.util.IpUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class WafIpAclRedisService {

    private static final Logger logger = LoggerFactory.getLogger(WafIpAclRedisService.class);
    private final WafIpMapper wafIpMapper;
    private final StringRedisTemplate redisTemplate;
    private final WafSiteStatusManager wafSiteStatusManager;

    private static final String CACHE_PREFIX = "waf:ip:"; // waf:ip:black:1 或 waf:ip:white:0

    public WafIpAclRedisService(WafIpMapper wafIpMapper, StringRedisTemplate redisTemplate, WafSiteStatusManager wafSiteStatusManager) {
        this.wafIpMapper = wafIpMapper;
        this.redisTemplate = redisTemplate;
        this.wafSiteStatusManager = wafSiteStatusManager;
    }

    /**
     * 添加IP规则
     */
    public boolean addIpRule(WafIp wafIp) {
        if(wafIp.getExpiresAt()==null || wafIp.getExpiresAt()==0){
            wafIp.setExpiresAt(4102415999000L);
        }
        int result = wafIpMapper.insertWafIp(wafIp);
        // 更新Redis缓存
        reloadWafIpToRedis();
        return result>0;
    }

    /**
     * 更新IP规则
     */
    public boolean updateIpRule(WafIp wafIp) {
        if(wafIp.getExpiresAt()==null || wafIp.getExpiresAt()==0){
            wafIp.setExpiresAt(4102415999000L);
        }
        int result = wafIpMapper.updateWafIp(wafIp);
        // 更新Redis缓存
        reloadWafIpToRedis();
        return result>0;
    }

    /**
     * 删除IP规则
     */
    public boolean deleteIpRule(int id) {
        int result = wafIpMapper.deleteWafIpById(id);
        // 更新Redis缓存
        reloadWafIpToRedis();
        return result>0;
    }

    /**
     * 分页查询
     * 获取所有IP列表
     */
    public Map<String,Object> getIpAllList(Map<String,Object> params) {
        Map<String,Object> result = new HashMap<>();
        result.put("total",wafIpMapper.findAllCount(params));
        result.put("records",wafIpMapper.findAll(params));
        return result;
    }

    /**
     * 获取启用的IP列表
     */
    public List<WafIp> getIpEnableList(int siteId, int type) {
        return wafIpMapper.findEnabledByListType(siteId, type);
    }


    /**
     * 重载 Redis 中的黑白名单。
     * 先写新 key、再删除废弃 key，避免"先删后建"窗口内黑白名单瞬时失效（穿透）。
     */
    public void reloadWafIpToRedis() {
        Set<String> before = scanKeys(CACHE_PREFIX + "*");
        Set<String> written = new java.util.HashSet<>();

        // 先加载全局名单 siteId = 0
        cacheSiteIpList(0, written);

        // 加载各站点名单
        Integer[] siteIds = wafSiteStatusManager.getRunningSiteIds();
        for (Integer siteId : siteIds) {
            cacheSiteIpList(siteId, written);
        }

        // 删除不再需要的旧 key
        for (String key : before) {
            if (!written.contains(key)) {
                redisTemplate.delete(key);
            }
        }
    }

    public void reloadIpToRedisForSite(int siteId) {
        cacheSiteIpList(siteId, new java.util.HashSet<>());
    }

    /** SCAN 替代 KEYS，避免大 key 空间下阻塞 Redis */
    private Set<String> scanKeys(String pattern) {
        Set<String> keys = new java.util.HashSet<>();
        try {
            redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<Set<String>>) connection -> {
                try (org.springframework.data.redis.core.Cursor<byte[]> cursor =
                             connection.scan(org.springframework.data.redis.core.ScanOptions.scanOptions()
                                     .match(pattern).count(500).build())) {
                    while (cursor.hasNext()) {
                        keys.add(new String(cursor.next(), java.nio.charset.StandardCharsets.UTF_8));
                    }
                }
                return keys;
            });
        } catch (Exception e) {
            Set<String> fallback = redisTemplate.keys(pattern);
            if (fallback != null) {
                keys.addAll(fallback);
            }
        }
        return keys;
    }

    private void cacheSiteIpList(int siteId, Set<String> written) {
        // 白名单
        List<WafIp> whiteList = wafIpMapper.findEnabledByListType(siteId, 1);
        cacheIpList(siteId, "white", whiteList, written);

        // 黑名单
        List<WafIp> blackList = wafIpMapper.findEnabledByListType(siteId, 2);
        cacheIpList(siteId, "black", blackList, written);
    }

    /**
     * 缓存单个 siteId、类型列表到 Redis
     */
    private void cacheIpList(int siteId, String type, List<WafIp> ipList, Set<String> written) {
        if (ipList == null || ipList.isEmpty()) return;

        for (WafIp wafIp : ipList) {
            if (wafIp.getExpiresAt() != null && System.currentTimeMillis() > wafIp.getExpiresAt()) {
                continue; // 已过期
            }
            long ttl = (wafIp.getExpiresAt() != null ? wafIp.getExpiresAt() - System.currentTimeMillis() : 3600_000);
            if (ttl <= 0) continue; // 避免负 TTL

            try {
                // 判断是单个 IP 还是 CIDR
                if (IpUtil.isValidIp(wafIp.getIpAddress())) {
                    String key = generateCacheKey(siteId, type, wafIp.getIpAddress());
                    redisTemplate.opsForValue().set(key, wafIp.getIpAddress(), ttl, TimeUnit.MILLISECONDS);
                    written.add(key);
                } else if (IpUtil.isValidCidr(wafIp.getIpAddress())) {
                    List<String> ips = IpUtil.expandCidrToIpList(wafIp.getIpAddress());
                    for (String ip : ips) {
                        String key = generateCacheKey(siteId, type, ip);
                        redisTemplate.opsForValue().set(key, ip, ttl, TimeUnit.MILLISECONDS);
                        written.add(key);
                    }
                } else if (IpUtil.isValidIpRange(wafIp.getIpAddress())) {
                    List<String> ips = IpUtil.expandIpRangeToList(wafIp.getIpAddress());
                    for (String ip : ips) {
                        String key = generateCacheKey(siteId, type, ip);
                        redisTemplate.opsForValue().set(key, ip, ttl, TimeUnit.MILLISECONDS);
                        written.add(key);
                    }
                }
            } catch (IllegalArgumentException e) {
                // 超宽网段（如 0.0.0.0/0）拒绝展开，防止 OOM/打爆 Redis；单条规则跳过不影响其它规则
                logger.warn("IP 规则跳过（网段过大或非法）: siteId={} ip={}: {}", siteId, wafIp.getIpAddress(), e.getMessage());
            }
        }
    }


    private String generateCacheKey(int siteId, String type, String ip) {
        return CACHE_PREFIX + type + ":" + siteId + ":" + ip;
    }
}

