package org.example.miniwaf.task;


import org.example.miniwaf.model.entity.WafCcTracker;
import org.example.miniwaf.service.impl.WafCcTrackerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class CcDataPersistTask {

    private static final Logger logger = LoggerFactory.getLogger(CcDataPersistTask.class);

    private final StringRedisTemplate redisTemplate;
    private final WafCcTrackerService trackerService;

    public CcDataPersistTask(StringRedisTemplate redisTemplate, WafCcTrackerService trackerService) {
        this.redisTemplate = redisTemplate;
        this.trackerService = trackerService;
    }

    @Scheduled(fixedRate = 30_000) // 每 30 秒执行
    public void persistAllCcData() {
        Set<String> keys = redisTemplate.keys("cc:ip:*");
        if (keys == null || keys.isEmpty()) return;

        for (String key : keys) {
            // 单条 key 解析/入库异常不能中断整批，否则一个脏 key 导致后续全部丢失
            try {
                Map<Object, Object> map = redisTemplate.opsForHash().entries(key);
                if (map.isEmpty()) continue;

                // key 形如 cc:ip:{siteId}:{ip}，IPv6 地址含冒号，不能按冒号整体切分
                String rest = key.substring("cc:ip:".length());
                int sep = rest.indexOf(':');
                if (sep <= 0 || sep >= rest.length() - 1) continue;
                Integer siteId = Integer.parseInt(rest.substring(0, sep));
                String ip = rest.substring(sep + 1);

                int count = map.get("count") != null ? Integer.parseInt(map.get("count").toString()) : 0;
                long firstRequest = map.get("firstRequest") != null ? Long.parseLong(map.get("firstRequest").toString()) : System.currentTimeMillis();
                long lastRequest = map.get("lastRequest") != null ? Long.parseLong(map.get("lastRequest").toString()) : System.currentTimeMillis();
                if (map.get("blockedUntil") != null) {
                    Long blockedUntil = Long.parseLong(map.get("blockedUntil").toString());
                    WafCcTracker tracker = new WafCcTracker(siteId, ip, count, firstRequest, lastRequest, blockedUntil);
                    trackerService.upsertTracker(tracker);
                }
            } catch (Exception e) {
                logger.warn("CC 记录入库跳过 key={}: {}", key, e.toString());
            }
        }
        logger.info("cc攻击入库");
    }
}
