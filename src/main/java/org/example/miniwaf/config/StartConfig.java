package org.example.miniwaf.config;


import org.example.miniwaf.service.impl.WafIpAclRedisService;
import org.example.miniwaf.service.impl.RbacService;
import org.example.miniwaf.service.impl.WafService;
import org.example.miniwaf.service.impl.WafUserService;
import org.example.miniwaf.service.inf.WafRuleServiceInf;
import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class StartConfig {
    private static final Logger logger = LoggerFactory.getLogger(StartConfig.class);
    private final WafRuleServiceInf ruleService;
    private final WafIpAclRedisService wafIpRedisService;
    private final WafService wafService;
    private final WafUserService wafUserService;
    private final RbacService rbacService;

    public StartConfig(WafRuleServiceInf ruleService, WafIpAclRedisService wafIpRedisService, WafSiteStatusManager wafSiteStatusManager, WafService wafService, WafUserService wafUserService, RbacService rbacService) {
        this.ruleService = ruleService;
        this.wafIpRedisService = wafIpRedisService;
        this.wafService = wafService;
        this.wafUserService = wafUserService;
        this.rbacService = rbacService;
    }

    @PostConstruct
    public void init() throws InterruptedException {
        logger.info("项目初始化");
        ruleService.reloadRules();
        wafIpRedisService.reloadWafIpToRedis();
        logger.info("规则加载完成");
        logger.info("项目初始化完成");
        wafUserService.createDefaultAdmin();
        try {
            Integer adminRoleId = rbacService.ensureAdminRoleWithAllMenus();
            // 将 admin 用户绑定 admin 角色（幂等）
            // 简单做法：调用 setRolesForUser 覆盖绑定
            // 取 admin 用户ID
            try {
                Integer adminUserId = wafUserService.findByUsername("admin").getUserId();
                rbacService.setRolesForUser(adminUserId, java.util.Collections.singletonList(adminRoleId));
            } catch (Exception ignore) {}
        } catch (Exception e) {
            logger.warn("RBAC初始化失败: {}", e.getMessage());
        }

        // 自动恢复上次运行中的站点（应用/容器重启后免手动再启动）
        try {
            java.util.List<org.example.miniwaf.model.entity.WafSite> sites = wafService.getWafLists();
            if (sites != null) {
                for (org.example.miniwaf.model.entity.WafSite site : sites) {
                    if (site == null || site.getSiteId() == null) {
                        continue;
                    }
                    if (Boolean.TRUE.equals(site.getStatus())) {
                        if (wafService.startWaf(site.getSiteId()) != null) {
                            logger.info("已自动恢复运行站点: siteId={}", site.getSiteId());
                        } else {
                            logger.warn("站点自动恢复失败(端口占用或配置异常): siteId={}", site.getSiteId());
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("站点自动恢复异常: {}", e.getMessage());
        }
    }
}
