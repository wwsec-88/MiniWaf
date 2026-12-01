package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.WafCcTrackerMapper;
import org.example.miniwaf.model.entity.WafCcTracker;
import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class WafCcTrackerService {

    private final WafCcTrackerMapper trackerMapper;
    private final StringRedisTemplate redisTemplate;

    public WafCcTrackerService(WafCcTrackerMapper trackerMapper, StringRedisTemplate redisTemplate) {
        this.trackerMapper = trackerMapper;
        this.redisTemplate = redisTemplate;
    }

    public Map<String,Object> getCcLists(Map<String, Object> params) {
        Map<String,Object> result = new HashMap<>();
        result.put("total", trackerMapper.getCcTrackerCount(params));
        result.put("records", trackerMapper.getCcTrackers(params));
        return result;
    }

    public int getCcTrackerCount(Map<String, Object> params) {
        return trackerMapper.getCcTrackerCount(params);
    }

    public boolean deleteCcTracker(int id) {
        WafCcTracker wafCcTracker = trackerMapper.selectById(id);

        if (wafCcTracker != null) {
            // 删除实际计数与封禁 key（key 必须与 WafIpChecker 中一致，否则管理端解封无效）
            redisTemplate.delete("cc:ip:" + wafCcTracker.getSiteId() + ":" + wafCcTracker.getIp());
            redisTemplate.delete("cc:block:" + wafCcTracker.getSiteId() + ":" + wafCcTracker.getIp());
        }

        int result=trackerMapper.deleteById(id);
        return result>0;
    }



    @Transactional
    public void upsertTracker(WafCcTracker tracker) {
        WafCcTracker existing = trackerMapper.selectBySiteAndIp(tracker.getSiteId(), tracker.getIp(),tracker.getWindowStart());
        if (existing == null) {
            trackerMapper.insert(tracker);
        } else {
            existing.setRequestCount(tracker.getRequestCount());
            existing.setLastRequest(tracker.getLastRequest());
            existing.setBlockedUntil(tracker.getBlockedUntil());
            trackerMapper.update(existing);
        }
    }

    @Transactional
    public boolean clearTimeOutCcIp() {
        return trackerMapper.clearTimeOut()>0;
    }

//    @Async
//    public void CcTrackerRecord(WafCcTracker wafCcTracker) {
//        if(getTracker(wafCcTracker.getSiteId(), wafCcTracker.getIp()).isEmpty()) {
//            insertTracker(wafCcTracker);
//        }else {
//            updateTracker(wafCcTracker);
//        }
//    }

}

