package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.WafLogMapper;
import org.example.miniwaf.model.entity.WafLog;
import org.example.miniwaf.service.inf.WafLogServiceInf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WafLogService implements WafLogServiceInf {
    private final WafLogMapper wafLogMapper;

    public WafLogService(WafLogMapper wafLogMapper) {
        this.wafLogMapper = wafLogMapper;
    }

    @Override
    public boolean saveLog(WafLog wafLog) {
        return wafLogMapper.insertLog(wafLog) > 0;
    }

    @Override
    public List<WafLog> getLogs(Map<String, Object> params) {
        return wafLogMapper.searchLogs(params);
    }

    @Override
    public int getLogCount(Map<String, Object> params) {
        return wafLogMapper.countSearchLogs(params);
    }

    @Override
    public WafLog getLogByLogId(String logId) {
        return wafLogMapper.getLogByLogId(logId);
    }

    @Override
    public List<Map<String, Object>> countByAttackTypeBetween(Long startTime, Long endTime) {
        return wafLogMapper.countByAttackTypeBetween(startTime, endTime);
    }

    public List<Map<String, Object>> countByDangerLevelBetween(Long startTime, Long endTime) {
        return wafLogMapper.countByDangerLevelBetween(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> topSourceIpBetween(Long startTime, Long endTime, Integer limit) {
        return wafLogMapper.topSourceIpBetween(startTime, endTime, limit);
    }

    @Override
    public List<Map<String, Object>> countPerHourBetween(Long startTime, Long endTime) {
        return wafLogMapper.countPerHourBetween(startTime, endTime);
    }

    @Override
    public int countBlockedBetween(Long startTime, Long endTime) {
        return wafLogMapper.countBlockedBetween(startTime, endTime);
    }

    @Override
    public int countSevereBetween(Long startTime, Long endTime) {
        return wafLogMapper.countSevereBetween(startTime, endTime);
    }

    @Override
    public int countUniqueSourceIpBetween(Long startTime, Long endTime) {
        return wafLogMapper.countUniqueSourceIpBetween(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> topUriBetween(Long startTime, Long endTime, Integer limit) {
        return wafLogMapper.topUriBetween(startTime, endTime, limit);
    }

    @Override
    public List<Map<String, Object>> topCityBetween(Long startTime, Long endTime, Integer limit) {
        return wafLogMapper.topCityBetween(startTime, endTime, limit);
    }
}
