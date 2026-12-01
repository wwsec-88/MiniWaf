package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafLog;
import org.example.miniwaf.service.impl.WafLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.Instant;

/**
 * 简单大屏数据接口（只读，不影响原有逻辑）
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final WafLogService wafLogService;

    public DashboardController(WafLogService wafLogService) {
        this.wafLogService = wafLogService;
    }

    /**
     * 近24小时攻击总览（按你的 Mapper 的查询能力做简单组合）
     */
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats(
            @RequestParam(value = "startTime", required = false) Long startTime,
            @RequestParam(value = "endTime", required = false) Long endTime) {
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        Map<String, Object> data = new HashMap<>();
        data.put("attacks24h", wafLogService.getLogCount(new HashMap<String, Object>(){{
            put("startTime", start); put("endTime", end);
        }}));
        data.put("blocked24h", wafLogService.countBlockedBetween(start, end));
        data.put("severe24h", wafLogService.countSevereBetween(start, end));
        data.put("uniqueIp24h", wafLogService.countUniqueSourceIpBetween(start, end));
        return ApiResponse.success(data);
    }

    /**
     * 实时最新攻击列表（右侧列表）
     */
    @GetMapping("/latest")
    public ApiResponse<List<WafLog>> latest(@RequestParam(value = "size", defaultValue = "10") int size) {
        size = org.example.miniwaf.util.PageUtil.clamp(size, 1, 100);
        Map<String, Object> params = new HashMap<>();
        params.put("limit", size);
        params.put("offset", 0);
        List<WafLog> list = wafLogService.getLogs(params);
        return ApiResponse.success(list);
    }

    // 近24小时：攻击类型饼图
    @GetMapping("/attack-type-pie")
    public ApiResponse<List<Map<String, Object>>> attackTypePie(
            @RequestParam(value = "startTime", required = false) Long startTime,
            @RequestParam(value = "endTime", required = false) Long endTime) {
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        return ApiResponse.success(wafLogService.countByAttackTypeBetween(start, end));
    }

    // 近24小时：危险等级分布
    @GetMapping("/danger-pie")
    public ApiResponse<List<Map<String, Object>>> dangerPie(
            @RequestParam(value = "startTime", required = false) Long startTime,
            @RequestParam(value = "endTime", required = false) Long endTime) {
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        return ApiResponse.success(wafLogService.countByDangerLevelBetween(start, end));
    }

    // 近24小时：Top5 IP
    @GetMapping("/top-ip")
    public ApiResponse<List<Map<String, Object>>> topIp(@RequestParam(value = "size", defaultValue = "5") int size,
                                                        @RequestParam(value = "startTime", required = false) Long startTime,
                                                        @RequestParam(value = "endTime", required = false) Long endTime) {
        size = org.example.miniwaf.util.PageUtil.clamp(size, 1, 100);
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        return ApiResponse.success(wafLogService.topSourceIpBetween(start, end, size));
    }

    // 近24小时：每小时趋势
    @GetMapping("/trend-24h")
    public ApiResponse<List<Map<String, Object>>> trend24h(@RequestParam(value = "startTime", required = false) Long startTime,
                                                           @RequestParam(value = "endTime", required = false) Long endTime) {
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        return ApiResponse.success(wafLogService.countPerHourBetween(start, end));
    }

    // 近24小时：热门URI TopN
    @GetMapping("/top-uri")
    public ApiResponse<List<Map<String, Object>>> topUri(@RequestParam(value = "size", defaultValue = "5") int size,
                                                        @RequestParam(value = "startTime", required = false) Long startTime,
                                                        @RequestParam(value = "endTime", required = false) Long endTime) {
        size = org.example.miniwaf.util.PageUtil.clamp(size, 1, 100);
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        return ApiResponse.success(wafLogService.topUriBetween(start, end, size));
    }

    // 近24小时：攻击城市 TopN
    @GetMapping("/top-city")
    public ApiResponse<List<Map<String, Object>>> topCity(@RequestParam(value = "size", defaultValue = "10") int size,
                                                          @RequestParam(value = "startTime", required = false) Long startTime,
                                                          @RequestParam(value = "endTime", required = false) Long endTime) {
        size = org.example.miniwaf.util.PageUtil.clamp(size, 1, 100);
        long end = endTime != null ? endTime : Instant.now().toEpochMilli();
        long start = startTime != null ? startTime : end - 24L * 3600 * 1000;
        return ApiResponse.success(wafLogService.topCityBetween(start, end, size));
    }
}


