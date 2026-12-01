package org.example.miniwaf.model.entity;

import lombok.Data;

@Data
public class WafRule {
    private Integer ruleId;
    private Integer siteId;
    private String fieldType;
    private String matchType;  // 匹配方式:contains/regex/equals
    private String pattern;
    private String action;     // 规则动作:block/log/pass
    // 用包装类型：null 表示“更新时未传该字段”（不修改），避免部分更新时被静默置为停用
    private Boolean enabled;
    private Integer dangerLevel;   //规则危险等级 1:低危 2:中危 3:高危 4:严重
    private Integer attackType;
    private Long createdAt;
    private Long updatedAt;


    public WafRule() {}

    public WafRule(int ruleId, String fieldType, String matchType, String pattern, String action, boolean enabled,int dangerLevel,int attackType) {
        this(ruleId, fieldType, matchType, pattern, action, Boolean.valueOf(enabled), dangerLevel, attackType);
    }

    public WafRule(int ruleId, String fieldType, String matchType, String pattern, String action, Boolean enabled,int dangerLevel,int attackType) {
        this.ruleId = ruleId;
        this.fieldType = fieldType;
        this.matchType = matchType;
        this.pattern = pattern;
        this.action = action;
        this.enabled = enabled;
        this.dangerLevel = dangerLevel;
        this.attackType=attackType;
    }

    public WafRule(WafRule oldRule) {
        this.ruleId = oldRule.ruleId;
        this.siteId = oldRule.siteId;
        this.fieldType = oldRule.fieldType;
        this.matchType = oldRule.matchType;
        this.pattern = oldRule.pattern;
        this.action = oldRule.action;
        this.enabled = oldRule.enabled;
        this.dangerLevel = oldRule.dangerLevel;
        this.attackType = oldRule.attackType;
        this.createdAt = oldRule.createdAt;
        this.updatedAt = oldRule.updatedAt;
    }
//    public boolean getEnabled() {
//        return this.enabled;
//    }


    @Override
    public String toString() {
        return "ruleId:"+ruleId + " fieldType:"+fieldType + " matchType:"+matchType + "action:"+action + " enabled:" +enabled;
    }
}
