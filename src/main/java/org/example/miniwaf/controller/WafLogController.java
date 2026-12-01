package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafLog;
import org.example.miniwaf.service.impl.WafLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/log")
public class WafLogController {
    private final WafLogService wafLogService;

    public WafLogController(WafLogService wafLogService) {
        this.wafLogService = wafLogService;
    }

    /**
     * @param params 请求参数，支持以下字段：
     *       - size: 每页条数，默认10
     *       - page: 当前页码，默认1
     *       - siteId: 站点ID，精确匹配
     *       - sourceIp: 客户端IP，非空精确匹配
     *       - attackType: 攻击类型，精确匹配
     *       - dangerLevel: 危险等级，精确匹配
     *       - startTime: 开始时间（毫秒时间戳），查询 log_time 大于等于该值
     *       - endTime: 结束时间（毫秒时间戳），查询 log_time 小于等于该值
     * */
    @PostMapping("/lists")
    public ApiResponse<Map> getAllLists(@RequestBody Map<String,Object> params) {
        int size = org.example.miniwaf.util.PageUtil.clampSize(params.get("size"));
        int page = org.example.miniwaf.util.PageUtil.clampPage(params.get("page"));
        int offset = (page - 1) * size;
        params.put("offset", offset);
        params.put("limit", size);

        Map<String, Object> result = new HashMap<>();
        result.put("data", wafLogService.getLogs(params));
        result.put("total", wafLogService.getLogCount(params));
        return ApiResponse.success(result);
    }
    @GetMapping("/log/{logId}")
    public ApiResponse<WafLog> getLogById(@PathVariable("logId") String logId) {
        // 根据 UUID 查询日志
        WafLog log = wafLogService.getLogByLogId(logId);
        if (log == null) {
            return ApiResponse.error("未找到对应日志");
        }
        return ApiResponse.success(log);
    }
}
