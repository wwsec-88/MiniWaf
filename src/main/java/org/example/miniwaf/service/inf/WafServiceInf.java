package org.example.miniwaf.service.inf;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.WafSite;

import java.util.List;

public interface WafServiceInf {

    ApiResponse<WafSite> createWaf(WafSite wafSite);
    WafSite startWaf(int siteId);

    boolean stopWaf(int siteId);

    boolean updateSiteLevel(int siteId, int level);

    boolean updateSite(WafSite wafSite);

    WafSite getWafById(int siteId);

    List<WafSite> getWafLists();
}
