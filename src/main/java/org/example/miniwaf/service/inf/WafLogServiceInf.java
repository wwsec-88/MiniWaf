package org.example.miniwaf.service.inf;

import org.example.miniwaf.model.entity.WafLog;

import java.util.List;
import java.util.Map;

public interface WafLogServiceInf {
    boolean saveLog(WafLog wafLog);
    WafLog getLogByLogId(String logId);

    List<WafLog> getLogs(Map<String, Object> params);
     int getLogCount(Map<String, Object> params);

     // 统计接口
     List<Map<String, Object>> countByAttackTypeBetween(Long startTime, Long endTime);
     List<Map<String, Object>> topSourceIpBetween(Long startTime, Long endTime, Integer limit);
     List<Map<String, Object>> countPerHourBetween(Long startTime, Long endTime);

     // 增强统计
     int countBlockedBetween(Long startTime, Long endTime);
     int countSevereBetween(Long startTime, Long endTime);
     int countUniqueSourceIpBetween(Long startTime, Long endTime);
     List<Map<String, Object>> topUriBetween(Long startTime, Long endTime, Integer limit);
     List<Map<String, Object>> topCityBetween(Long startTime, Long endTime, Integer limit);
}
