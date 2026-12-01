package org.example.miniwaf.controller;


import org.example.miniwaf.model.dto.ApiResponse;

import org.example.miniwaf.model.entity.WafCcTracker;
import org.example.miniwaf.service.impl.WafCcTrackerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cc")
public class WafCcController {

    private final WafCcTrackerService wafCcTrackerService;

    public WafCcController(WafCcTrackerService wafCcTrackerService) {
        this.wafCcTrackerService = wafCcTrackerService;
    }

    @PostMapping("/lists")
    public ApiResponse getCcLists(@RequestBody Map<String,Object> params){
        int size = org.example.miniwaf.util.PageUtil.clampSize(params.get("size"));
        int page = org.example.miniwaf.util.PageUtil.clampPage(params.get("page"));
        int offset = (page - 1) * size;
        params.put("offset", offset);
        params.put("limit", size);

        Map<String, Object> ccLists = wafCcTrackerService.getCcLists(params);

        return ApiResponse.success(ccLists);

    }

    @PostMapping("/countsTime")
    public ApiResponse getCcCountsTime(@RequestBody Map<String,Object> params){
        int ccCountsTime = wafCcTrackerService.getCcTrackerCount(params);
        return ApiResponse.success(ccCountsTime);
    }

    @GetMapping("/del")
    public ApiResponse delCcLists(@RequestParam Integer ccId){
        Boolean flag = wafCcTrackerService.deleteCcTracker(ccId);
        if(flag){
            return ApiResponse.success("删除成功");
        }
        return ApiResponse.error("删除失败");

    }
}
