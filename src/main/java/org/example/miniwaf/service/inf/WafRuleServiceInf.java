package org.example.miniwaf.service.inf;

import org.example.miniwaf.model.entity.WafRule;

import java.util.List;
import java.util.Map;

/**
 * 规则服务接口
 * 该接口定义了与WAF(Web Application Firewall)规则相关的一系列操作方法
 * 包括获取全局规则、站点规则、添加、更新、删除规则等功能
 */
public interface WafRuleServiceInf {
    /**
     * 根据站点ID获取该站点的所有启用规则
     * @param siteId 站点ID
     * @return 返回启用的WafRule规则列表
     */
    List<WafRule> getSiteEnableRulesBySiteId(int siteId);
    /**
     * 获取所有全局启用的规则
     * @return 返回全局启用的WafRule规则列表
     */
    List<WafRule> getGlobalEnableRules();
    /**
     * 获取所有全局规则（包括启用和禁用的）
     * @return 返回所有的全局WafRule规则列表
     */
    Map<String,Object> getGlobalAllRules(int size, int offset);
    /**
     * 获取所有站点规则（包括启用和禁用的）
     * @return 返回所有的站点WafRule规则列表
     */
    Map<String,Object> getSiteAllRules(int size,int offset);
    /**
     * 根据站点ID获取该站点的所有规则（包括启用和禁用的）
     * @param siteId 站点ID
     * @return 返回指定站点的所有WafRule规则列表
     */
    List<WafRule> getSiteAllRulesBySiteId(int siteId);
    /**
     * 更新全局规则
     * @param rule 要更新的WafRule规则对象
     * @return 返回更新操作影响的行数
     */
    boolean updateGlobalRule(WafRule rule);
    /**
     * 添加新的全局规则
     * @param rule 要添加的WafRule规则对象
     * @return 返回添加操作影响的行数
     */
    boolean addGlobalRule(WafRule rule);
    /**
     * 删除全局规则
     * @param ruleId 要删除的规则ID
     * @return 返回删除操作影响的行数
     */
    boolean deleteGlobalRule(int ruleId);
    /**
     * 更新站点规则
     * @param rule 要更新的WafRule规则对象
     * @return 返回更新操作影响的行数
     */
    boolean updateSiteRule(WafRule rule);
    /**
     * 添加新的站点规则
     * @param rule 要添加的WafRule规则对象
     * @return 返回添加操作影响的行数
     */
    boolean addSiteRule(WafRule rule);
    /**
     * 删除站点规则
     * @param ruleId 要删除的规则ID
     * @return 返回删除操作影响的行数
     */
    boolean deleteSiteRule(int ruleId);
    /**
     * 重新加载所有规则
     * 该方法通常在规则配置发生变化后调用，以使新的规则配置生效
     */
    void reloadRules();

//    List<WafRule> getWafCheckRules(int siteId);

    List<WafRule> searchGlobalRules(Map<String, Object> params);
    int countSearchGlobalRules(Map<String, Object> params);
    List<WafRule> searchSiteRules(Map<String, Object> params);
    int countSearchSiteRules(Map<String, Object> params);
}
