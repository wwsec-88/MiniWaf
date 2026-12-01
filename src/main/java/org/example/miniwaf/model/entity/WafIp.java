package org.example.miniwaf.model.entity;


import lombok.Data;

/**
 * WAF IP黑白名单实体类
 */
@Data
public class WafIp {

    private Integer id;

    private Integer siteId; // 0表示全局，其他表示特定站点

    private String ipAddress; // 支持单个IP、CIDR格式

    private Integer listType; // 1:白名单 2:黑名单

    private String description; // 描述信息

    private Boolean enabled = true; // 是否启用

    private Long expiresAt; // 过期时间戳（毫秒），4102415999000 表示2099-12-31 23:59:59过期

    private Long createdAt; // 创建时间戳（毫秒）

    private Long updatedAt; // 更新时间戳（毫秒）

    private String createdBy; // 创建者

    // 辅助方法
    public boolean isWhitelist() {
        return listType != null && listType == 1;
    }

    public boolean isBlacklist() {
        return listType != null && listType == 2;
    }

    public boolean isExpired() {
        return expiresAt != null && System.currentTimeMillis() > expiresAt;
    }

    public boolean isGlobal() {
        return siteId != null && siteId == 0;
    }
}