package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.WafRule;

import java.util.List;
import java.util.Map;

/**
 * WafRuleMapper接口
 * 负责WAF规则相关的数据库操作
 */
@Mapper
public interface WafRuleMapper {

    /**
     * 查询所有启用的全局规则
     * @return 启用的全局规则列表
     */
    List<WafRule> getGlobalEnableRules();

    /**
     * 分页查询全局规则
     * @param size 每页大小
     * @param offset 偏移量
     * @return 分页的全局规则列表
     */
    List<WafRule> getGlobalAllRules(@Param("size") int size, @Param("offset") int offset);

    /**
     * 查询全局规则总数
     * @return 规则总数
     */
    int countGlobalRules();

    /**
     * 更新全局规则
     * @param rule 规则实体
     * @return 受影响行数
     */
    int updateGlobalRule(WafRule rule);

    /**
     * 添加全局规则
     * @param rule 规则实体
     * @return 受影响行数
     */
    int addGlobalRule(WafRule rule);

    /**
     * 删除全局规则
     * @param ruleId 规则ID
     * @return 受影响行数
     */
    int deleteGlobalRule(@Param("ruleId") int ruleId);

    /**
     * 查询指定站点已启用规则
     * @param siteId 站点ID
     * @return 启用规则列表
     */
    List<WafRule> getSiteEnableRules(@Param("siteId") int siteId);

    /**
     * 分页查询所有站点规则
     * @param size 每页大小
     * @param offset 偏移量
     * @return 站点规则列表
     */
    List<WafRule> getAllSiteRules(@Param("size") int size, @Param("offset") int offset);

    /**
     * 查询站点规则总数
     * @return 规则总数
     */
    int countSiteRules();

    /**
     * 更新站点规则
     * @param rule 规则实体
     * @return 受影响行数
     */
    int updateSiteRule(WafRule rule);

    /**
     * 添加站点规则
     * @param rule 规则实体
     * @return 受影响行数
     */
    int addSiteRule(WafRule rule);

    /**
     * 删除站点规则
     * @param ruleId 规则ID
     * @return 受影响行数
     */
    int deleteSiteRule(@Param("ruleId") int ruleId);

    /**
     * 查询指定站点所有规则
     * @param siteId 站点ID
     * @return 规则列表
     */
    List<WafRule> getFindSiteAllRules(@Param("siteId") int siteId);

    /**
     * @param params 查询参数，Map 的可选 key：
     *               - enabled      : Boolean  是否启用
     *               - fieldType    : String   字段类型（例如 "args"、"header"）
     *               - pattern      : String   规则正则表达式（支持模糊匹配）
     *               - action       : String   动作类型（如 "record"、"block"）
     *               - dangerLevel  : Integer  危险等级
     *               - attackType   : Integer  攻击类型 ID
     *               - offset       : Integer  分页偏移量
     *               - size        : Integer  分页条数
     * @return 全局规则列表
     * */
    List<WafRule> searchGlobalRules(Map<String, Object> params);

    int countSearchGlobalRules(Map<String, Object> params);

    /**
     * @param params 查询参数，Map 的可选 key：
     *               - siteId       : Integer  站点ID
     *               - enabled      : Boolean  是否启用
     *               - fieldType    : String   字段类型（例如 "args"、"header"）
     *               - pattern      : String   规则正则表达式（支持模糊匹配）
     *               - action       : String   动作类型（如 "record"、"block"）
     *               - dangerLevel  : Integer  危险等级
     *               - attackType   : Integer  攻击类型 ID
     *               - offset       : Integer  分页偏移量
     *               - size        : Integer  分页条数
     * @return 全局规则列表
     * */
    List<WafRule> searchSiteRules(Map<String, Object> params);

    int countSearchSiteRules(Map<String, Object> params);
}
