package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafRule;
import org.example.miniwaf.service.impl.AttackTypeService;
import org.example.miniwaf.service.impl.WafRuleService;
import org.example.miniwaf.service.impl.WafService;
import org.example.miniwaf.util.PageUtil;
import org.example.miniwaf.util.SmartDecoder;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rule")
public class RuleController {

    private static final List<String> ALLOWED_MATCH_TYPES = Arrays.asList("contains", "regex", "equals");
    private static final List<String> ALLOWED_ACTIONS = Arrays.asList("block", "log", "pass");
    private static final List<String> ALLOWED_FIELD_TYPES = Arrays.asList(
            "args", "args_get", "args_post", "request_body", "uri", "query",
            "header", "headers", "request_headers", "cookie", "cookies", "request_cookies",
            "user_agent", "request_useragent", "request_filename", "http_method", "content_type",
            "uploaded_file_exts");

    private final AttackTypeService attackTypeService;
    private final WafService wafService;
    private final WafRuleService wafRuleService;

    public RuleController(AttackTypeService attackTypeService, WafService wafService, WafRuleService wafRuleService) {
        this.attackTypeService = attackTypeService;
        this.wafService = wafService;
        this.wafRuleService = wafRuleService;
    }

    @PostMapping("/global/lists")
    public ApiResponse<Map> getAllLists(@RequestBody Map<String,Object> params) {
        int size = PageUtil.clampSize(params.get("size"));
        int page = PageUtil.clampPage(params.get("page"));
        params.put("offset", (page - 1) * size);
        params.put("size", size);

        Map<String,Object> result = new HashMap<>();
        List<WafRule> records = wafRuleService.searchGlobalRules(params);
        int total = wafRuleService.countSearchGlobalRules(params);
        result.put("records", records);
        result.put("total", total);

        return ApiResponse.success(result);
    }

    @PostMapping("/site/lists")
    public ApiResponse<Map> getSiteLists(@RequestBody Map<String,Object> params) {
        int size = PageUtil.clampSize(params.get("size"));
        int page = PageUtil.clampPage(params.get("page"));
        params.put("offset", (page - 1) * size);
        params.put("size", size);

        Map<String,Object> siteAllRules = new HashMap<>();
        List<WafRule> records = wafRuleService.searchSiteRules(params);
        int total = wafRuleService.countSearchSiteRules(params);
        siteAllRules.put("records", records);
        siteAllRules.put("total", total);

        return ApiResponse.success(siteAllRules);
    }

    @PostMapping("/global/add")
    public ApiResponse<String> addGlobalRule(@RequestBody WafRule rule) {
        String err = validateRule(rule, true);
        if (err != null) {
            return ApiResponse.error(err);
        }
        // 新增规则默认启用（请求未显式传 enabled 时）
        if (rule.getEnabled() == null) {
            rule.setEnabled(true);
        }
        if (wafRuleService.addGlobalRule(rule)) {
            return ApiResponse.success("添加成功");
        }
        return ApiResponse.error("添加失败");
    }

    @PostMapping("/site/add")
    public ApiResponse<String> addSiteRule(@RequestBody WafRule rule) {
        if (rule.getSiteId() == null) {
            return ApiResponse.error("siteId 不能为空");
        }
        if (wafService.getWafById(rule.getSiteId()) == null) {
            return ApiResponse.error("siteId 不存在");
        }
        String err = validateRule(rule, true);
        if (err != null) {
            return ApiResponse.error(err);
        }
        // 新增规则默认启用（请求未显式传 enabled 时）
        if (rule.getEnabled() == null) {
            rule.setEnabled(true);
        }
        if (wafRuleService.addSiteRule(rule)) {
            return ApiResponse.success("添加成功");
        }
        return ApiResponse.error("添加失败");
    }

    @PostMapping("/global/update")
    public ApiResponse<String> updateGlobalRule(@RequestBody WafRule rule) {
        if (rule.getRuleId() == null) {
            return ApiResponse.error("RuleId 不能为空");
        }
        String err = validateRule(rule, false);
        if (err != null) {
            return ApiResponse.error(err);
        }
        boolean flag = wafRuleService.updateGlobalRule(rule);
        if (flag) {
            return ApiResponse.success("更新成功");
        } else {
            return ApiResponse.error("更新失败");
        }
    }

    @PostMapping("/site/update")
    public ApiResponse<String> updateSiteRule(@RequestBody WafRule rule) {
        if (rule.getRuleId() == null) {
            return ApiResponse.error("RuleId 不能为空");
        }
        String err = validateRule(rule, false);
        if (err != null) {
            return ApiResponse.error(err);
        }
        boolean flag = wafRuleService.updateSiteRule(rule);
        if (flag) {
            return ApiResponse.success("更新成功");
        } else {
            return ApiResponse.error("更新失败");
        }
    }

    @GetMapping("/global/delete")
    public ApiResponse<String> deleteGlobalRule(@RequestParam int ruleId) {
        boolean flag = wafRuleService.deleteGlobalRule(ruleId);
        if (flag) {
            return ApiResponse.success("删除成功");
        } else {
            return ApiResponse.error("删除失败");
        }
    }

    @GetMapping("/site/delete")
    public ApiResponse<String> deleteSiteRule(@RequestParam int ruleId) {
        boolean flag = wafRuleService.deleteSiteRule(ruleId);
        if (flag) {
            return ApiResponse.success("删除成功");
        } else {
            return ApiResponse.error("删除失败");
        }
    }

    @GetMapping("/counts")
    public ApiResponse<Map<String, Integer>> ruleCounts() {
        Map<String, Object> params = new HashMap<>();
        int globalTotal = wafRuleService.countSearchGlobalRules(params);
        int siteTotal = wafRuleService.countSearchSiteRules(params);
        Map<String, Integer> result = new HashMap<>();
        result.put("globalTotal", globalTotal);
        result.put("siteTotal", siteTotal);
        result.put("total", globalTotal + siteTotal);

        return ApiResponse.success(result);
    }

    /**
     * 规则校验（新增全量校验 / 更新时只校验请求中携带的字段）。
     * 返回 null 表示通过，否则返回错误信息。
     *
     * @param requireAll true=新增（核心字段必填），false=更新（只校验非空字段）
     */
    private String validateRule(WafRule rule, boolean requireAll) {
        if (rule == null) {
            return "请求体不能为空";
        }
        if (requireAll) {
            if (rule.getFieldType() == null || rule.getFieldType().trim().isEmpty()) {
                return "fieldType 不能为空";
            }
            if (rule.getMatchType() == null || rule.getMatchType().trim().isEmpty()) {
                return "matchType 不能为空";
            }
            if (rule.getPattern() == null || rule.getPattern().trim().isEmpty()) {
                return "pattern 不能为空";
            }
            if (rule.getAction() == null || rule.getAction().trim().isEmpty()) {
                return "action 不能为空";
            }
            if (rule.getAttackType() == null) {
                return "attackType 不能为空";
            }
            if (rule.getDangerLevel() == null) {
                return "dangerLevel 不能为空";
            }
        }

        if (rule.getFieldType() != null && !ALLOWED_FIELD_TYPES.contains(rule.getFieldType().trim().toLowerCase())) {
            return "fieldType 不合法";
        }
        if (rule.getMatchType() != null && !ALLOWED_MATCH_TYPES.contains(rule.getMatchType().trim().toLowerCase())) {
            return "matchType 必须是 contains / regex / equals";
        }
        if (rule.getAction() != null && !ALLOWED_ACTIONS.contains(rule.getAction().trim().toLowerCase())) {
            return "action 必须是 block / log / pass";
        }
        if (rule.getDangerLevel() != null && (rule.getDangerLevel() < 1 || rule.getDangerLevel() > 4)) {
            return "dangerLevel 必须是 1~4";
        }
        if (rule.getPattern() != null && rule.getPattern().length() > 2048) {
            return "pattern 过长（最大 2048 字符）";
        }
        if (rule.getAttackType() != null && attackTypeService.getAttackTypeById(rule.getAttackType()) == null) {
            return "攻击类型不存在";
        }
        // 正则语法校验（更新时携带了 pattern 且 matchType 为 regex，或新增时）
        if (rule.getPattern() != null && rule.getMatchType() != null
                && "regex".equalsIgnoreCase(rule.getMatchType().trim())
                && !SmartDecoder.isValidRegex(rule.getPattern())) {
            return "正则表达式不合法";
        }
        return null;
    }
}
