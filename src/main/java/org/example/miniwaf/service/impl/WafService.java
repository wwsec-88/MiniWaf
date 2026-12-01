package org.example.miniwaf.service.impl;

import org.example.miniwaf.proxy.ProxyServerHolder;
import org.example.miniwaf.mapper.WafSiteMapper;
import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.dto.ProxyConfig;
import org.example.miniwaf.model.entity.WafSite;
import org.example.miniwaf.service.inf.WafServiceInf;
import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WafService implements WafServiceInf {
    private static final Logger logger = LoggerFactory.getLogger(WafService.class);
    private final WafSiteStatusManager wafSiteStatusManager;

    private final WafSiteMapper wafSiteMapper;
    private final WafRuleService wafRuleService;
    private final WafIpAclRedisService wafIpService;

    public WafService(WafSiteStatusManager wafSiteStatusManager, WafSiteMapper wafSiteMapper, WafRuleService wafRuleService , WafIpAclRedisService wafIpService) {
        this.wafSiteStatusManager = wafSiteStatusManager;
        this.wafSiteMapper = wafSiteMapper;
        this.wafRuleService = wafRuleService;
        this.wafIpService=wafIpService;
    }


    @Override
    public ApiResponse<WafSite> createWaf(WafSite wafSite) {

        int flag = wafSiteMapper.addWafSite(wafSite);
        if (flag == 0) {
            return ApiResponse.error("Add waf site failed");
        }

        return ApiResponse.success(wafSite);
    }

    @Override
    public WafSite startWaf(int siteId) {
        WafSite wafSite = wafSiteMapper.getWafSiteBySiteId(siteId);
        if (wafSite == null) {
            return null;
        }

        // 幂等：已在运行直接返回，防止重复启动
        if (wafSiteStatusManager.isRunning(siteId)) {
            wafSite.setStatus(true);
            return wafSite;
        }

        ProxyConfig proxyConfig = new ProxyConfig(wafSite);
        ProxyServerHolder proxyServerHolder = new ProxyServerHolder(siteId, proxyConfig);
        try {
            // 先启动代理，成功后再写 DB 状态：端口占用等失败时 DB 不会错误地显示“运行中”
            proxyServerHolder.start();
            wafSite.setStatus(true);
            if (wafSiteMapper.updateWafSiteStatusById(wafSite) <= 0) {
                // DB 写失败，回滚运行时状态
                try { proxyServerHolder.stop(); } catch (Exception ignore) { }
                return null;
            }
            wafSiteStatusManager.addSite(siteId, proxyServerHolder);
        } catch (Exception e) {
            logger.error("启动 WAF 站点失败: siteId={}", siteId, e);
            try { proxyServerHolder.stop(); } catch (Exception ignore) { }
            wafSiteStatusManager.removeSite(siteId);
            return null;
        }
        wafRuleService.reloadRuleForSite(wafSite.getSiteId());
        wafIpService.reloadIpToRedisForSite(wafSite.getSiteId());
        return wafSite;
    }

    @Override
    public boolean stopWaf(int siteId) {
        ProxyServerHolder proxyServerHolder = wafSiteStatusManager.getProxyServerMap().get(siteId);
        WafSite wafSite = getWafById(siteId);
        if (wafSite == null) {
            return false;
        }
        wafSite.setStatus(false);

        if (proxyServerHolder != null) {
            try {
                // 先停代理，再移除注册与写库，保证状态一致
                proxyServerHolder.stop();
            } catch (Exception e) {
                logger.error("停止 WAF 站点异常: siteId={}", siteId, e);
            } finally {
                wafSiteStatusManager.removeSite(siteId);
            }
        }
        boolean updated = wafSiteMapper.updateWafSiteStatusById(wafSite) > 0;
        wafRuleService.reloadRules();
        wafIpService.reloadWafIpToRedis();
        return updated;
    }
    @Override
    public boolean updateSiteLevel(int siteId, int level) {
        WafSite wafSite = getWafById(siteId);
        if (wafSite == null) {
            return false;
        }
        wafSite.setProtectLevel(level);
        // 无论站点是否运行都先落库，避免“修改成功”但下次启动仍用旧等级
        if (wafSiteMapper.updateWafSiteProtectLevelById(wafSite) <= 0) {
            return false;
        }
        // 运行中的站点同步内存配置
        ProxyServerHolder proxyServerHolder = wafSiteStatusManager.getProxyServerMap().get(siteId);
        if (proxyServerHolder != null) {
            try {
                proxyServerHolder.updateProxyConfigLevel(level);
            } catch (Exception e) {
                logger.error("同步运行中站点防护等级失败: siteId={}", siteId, e);
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean updateSite(WafSite wafSite) {
//        WafSite oldSite = getWafById(wafSite.getSiteId());
//        if(oldSite==null||oldSite.getStatus()){
//            return false;
//        }
        if(wafSiteStatusManager.isRunning(wafSite.getSiteId())){
            return false;
        }
        if(wafSiteMapper.updateWafSiteById(wafSite)>0){
            return true;
        }
        return false;
    }

    @Override
    public WafSite getWafById(int siteId) {
        WafSite wafSite = wafSiteMapper.getWafSiteBySiteId(siteId);
        return wafSite;
    }

    @Override
    public List<WafSite> getWafLists(){
        return wafSiteMapper.getWafSites();
    }
}
