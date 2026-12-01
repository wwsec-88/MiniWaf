package org.example.miniwaf.controller;


import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafIp;
import org.example.miniwaf.service.impl.WafIpAclRedisService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/acl")
public class WafIpAclController {
    private final WafIpAclRedisService wafIpService;

    public WafIpAclController(WafIpAclRedisService wafIpService) {
        this.wafIpService = wafIpService;
    }

    @PostMapping("/lists")
    public ApiResponse<Map<String , Object>> getAclLists(@RequestBody Map<String,Object> params) {
        int size = org.example.miniwaf.util.PageUtil.clampSize(params.get("size"));
        int page = org.example.miniwaf.util.PageUtil.clampPage(params.get("page"));
        int offset = (page - 1) * size;
        params.put("offset", offset);
        params.put("limit", size);

        Map<String, Object> ipAllList = wafIpService.getIpAllList(params);
        return ApiResponse.success(ipAllList);
    }

    @PostMapping("/add")
    public ApiResponse addAclLists(@RequestBody WafIp wafIp, @RequestAttribute("username") String username) {
        wafIp.setCreatedBy(username);
        boolean flag = wafIpService.addIpRule(wafIp);
        if(flag){
            return ApiResponse.success("添加成功");
        }
        return ApiResponse.error("添加失败");
    }

    @GetMapping("/del")
    public ApiResponse delAclLists(@RequestParam Integer aclId) {
        boolean flag = wafIpService.deleteIpRule(aclId);
        if(flag){
            return ApiResponse.success("删除成功");
        }
        return ApiResponse.error("删除失败");
    }

    @PostMapping("/update")
    public ApiResponse updateAclLists(@RequestBody WafIp wafIp, @RequestAttribute("username") String username) {
        wafIp.setCreatedBy(username);
        boolean flag = wafIpService.updateIpRule(wafIp);
        if(flag){
            return ApiResponse.success("更新成功");
        }
        return ApiResponse.error("更新失败");
    }

}
