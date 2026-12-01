package org.example.miniwaf.config;

import org.example.miniwaf.service.impl.WafService;
import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;

@Component
public class DestroyConfig {
    private static final Logger logger = LoggerFactory.getLogger(DestroyConfig.class);
    private final WafService wafService;
    private final WafSiteStatusManager wafSiteStatusManager;
    public DestroyConfig(WafService wafService, WafSiteStatusManager wafSiteStatusManager) {
        this.wafService = wafService;
        this.wafSiteStatusManager = wafSiteStatusManager;
    }

    @PreDestroy
    public void destroy() {
        logger.info("项目正在停止");
        // 停机只关闭运行时代理，不修改 DB 中的 status：
        // status 表达“期望运行”，应用/容器重启后由 StartConfig 自动恢复；
        // 只有管理员主动调用停止接口才会写 status=false
        Integer[] siteIds = wafSiteStatusManager.getRunningSiteIds();
        for (Integer siteId : siteIds) {
            try {
                org.example.miniwaf.proxy.ProxyServerHolder holder =
                        wafSiteStatusManager.getProxyServerMap().get(siteId);
                if (holder != null) {
                    holder.stop();
                }
                wafSiteStatusManager.removeSite(siteId);
            } catch (Exception e) {
                logger.warn("停止站点 {} 异常: {}", siteId, e.toString());
            }
        }
    }
}
