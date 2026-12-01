package org.example.miniwaf.service.impl;

import org.example.miniwaf.mapper.WafRuleMapper;
import org.example.miniwaf.model.entity.WafRule;
import org.example.miniwaf.service.inf.WafRuleServiceInf;
import org.example.miniwaf.service.manager.WafSiteStatusManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WafRuleService implements WafRuleServiceInf {

    private static final Logger logger = LoggerFactory.getLogger(WafRuleService.class);

    // volatile：Netty 检测线程读、管理线程整体替换，保证可见性
    private volatile Map<Integer, List<WafRule>> allRules = new ConcurrentHashMap<>();
    private final WafRuleMapper wafRuleMapper;
    private final WafSiteStatusManager wafSiteStatusManager;

    public WafRuleService(WafRuleMapper wafRuleMapper, WafSiteStatusManager wafSiteStatusManager) {
        this.wafRuleMapper = wafRuleMapper;
        this.wafSiteStatusManager = wafSiteStatusManager;
    }


    @Override
    public List<WafRule> getSiteEnableRulesBySiteId(int site_id) {

        List<WafRule> siteEnableRules = wafRuleMapper.getSiteEnableRules(site_id);
        return siteEnableRules;
    }

    @Override
    public List<WafRule> getGlobalEnableRules() {
        List<WafRule> globalEnableRules = wafRuleMapper.getGlobalEnableRules();
        return globalEnableRules;
    }

    @Override
    public Map<String,Object> getGlobalAllRules(int size,int offset) {
        List<WafRule> globalAllRules = wafRuleMapper.getGlobalAllRules(size,offset);
        int count = wafRuleMapper.countGlobalRules();
        Map<String,Object> result = new HashMap<>();
        result.put("total",count);
        result.put("records",globalAllRules);
        return result;
    }

    @Override
    public List<WafRule> searchGlobalRules(Map<String, Object> params){
        List<WafRule> globalAllRules = wafRuleMapper.searchGlobalRules(params);
        return globalAllRules;
    }
    @Override
    public int countSearchGlobalRules(Map<String, Object> params){
        int count = wafRuleMapper.countSearchGlobalRules(params);
        return count;
    }


    @Override
    public Map<String,Object> getSiteAllRules(int size,int offset) {
        List<WafRule> allSiteRules = wafRuleMapper.getAllSiteRules(size,offset);
        int count = wafRuleMapper.countSiteRules();
        Map<String,Object> result = new HashMap<>();
        result.put("total",count);
        result.put("records",allSiteRules);
        return result;
    }

    @Override
    public List<WafRule> getSiteAllRulesBySiteId(int site_id) {
        List<WafRule> siteRules = wafRuleMapper.getFindSiteAllRules(site_id);
        return siteRules;
    }
    @Override
    public List<WafRule> searchSiteRules(Map<String, Object> params){
        List<WafRule> siteAllRules = wafRuleMapper.searchSiteRules(params);
        return siteAllRules;
    }

    @Override
    public int countSearchSiteRules(Map<String, Object> params){
    // 调用WAF规则映射器查询符合条件的规则数量
        int count = wafRuleMapper.countSearchSiteRules(params);
    // 返回查询结果
        return count;
    }

    @Override
    public boolean updateGlobalRule(WafRule rule) {
        int flag = 0;
        flag = wafRuleMapper.updateGlobalRule(rule);
        if (flag > 0){
            reloadRules();
        }
        return flag>0;
    }

    @Override
    public boolean addGlobalRule(WafRule rule) {
        int flag = 0;
        flag = wafRuleMapper.addGlobalRule(rule);
        if (flag > 0){
            reloadRules();
        }
        return flag > 0;
    }

    @Override
    public boolean deleteGlobalRule(int ruleId) {
        int flag = 0;
        flag = wafRuleMapper.deleteGlobalRule(ruleId);
        if (flag > 0){
            reloadRules();
        }
        return flag>0;
    }

    @Override
    public boolean updateSiteRule(WafRule rule) {
        int flag = 0;
        flag = wafRuleMapper.updateSiteRule(rule);
        if (flag > 0){
            reloadRules();
        }
        return flag>0;
    }

    @Override
    public boolean addSiteRule(WafRule rule) {
        int flag = wafRuleMapper.addSiteRule(rule);
        if (flag > 0){
            reloadRules();
        }
        return flag>0;
    }

    @Override
    public boolean deleteSiteRule(int ruleId) {
        int flag = wafRuleMapper.deleteSiteRule(ruleId);
        if (flag > 0){
            reloadRules();
        }
        return flag>0;
    }

    @Override
    public void reloadRules() {
        Map<Integer, List<WafRule>> newRules = new ConcurrentHashMap<>();

        // 全局规则先获取，并用不可变列表包装
        List<WafRule> globalRules = Collections.unmodifiableList(getGlobalEnableRules());
        newRules.put(0, globalRules);

        // 依次加载每个站点规则，合并全局规则和站点规则
        Integer[] siteIds = wafSiteStatusManager.getRunningSiteIds();
        for (int siteId : siteIds) {
            List<WafRule> siteRules = getSiteEnableRulesBySiteId(siteId);

            List<WafRule> mergedRules = new ArrayList<>(globalRules.size() + siteRules.size());
            mergedRules.addAll(globalRules);
            mergedRules.addAll(siteRules);

            // 包装成不可变列表，防止检测过程中被修改
            newRules.put(siteId, Collections.unmodifiableList(mergedRules));
        }

        allRules = newRules;
        logger.info("reload rules success");
    }

    public void reloadRuleForSite(int siteId) {
        Map<Integer, List<WafRule>> newRules = new ConcurrentHashMap<>(allRules);

        List<WafRule> globalRules = newRules.getOrDefault(0, Collections.emptyList());
        List<WafRule> siteRules = getSiteEnableRulesBySiteId(siteId);

        List<WafRule> mergedRules = new ArrayList<>(globalRules.size() + siteRules.size());
        mergedRules.addAll(globalRules);
        mergedRules.addAll(siteRules);

        newRules.put(siteId, Collections.unmodifiableList(mergedRules));
        allRules = newRules;
        logger.info("reload site " + siteId + " rules success");
    }

    public List<WafRule> getWafCheckRules(int siteId) {
        return allRules.getOrDefault(siteId, allRules.getOrDefault(0, Collections.emptyList()));
    }
}
