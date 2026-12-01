package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.WafSite;

import java.util.List;

/**
 * WafSiteMapper接口
 * 这是一个数据访问层接口，用于与WafSite相关的数据库操作进行交互
 * 使用@Mapper注解标记为MyBatis的映射器接口
 */
@Mapper
public interface WafSiteMapper {
    /**
     * 获取所有的WafSite列表
     * @return 返回包含所有WafSite对象的列表
     */
    List<WafSite> getWafSites();
    /**
     * 根据站点ID获取单个WafSite对象
     * @param siteId 站点ID，通过@Param注解映射到SQL查询参数
     * @return 返回与指定siteId匹配的WafSite对象
     */
    WafSite getWafSiteBySiteId(@Param("siteId") Integer siteId);
    /**
     * 根据ID更新WafSite信息
     * @param wafSite 包含更新后信息的WafSite对象
     * @return 返回受影响的行数，表示更新操作是否成功
     */
    int updateWafSiteById(WafSite wafSite);

    int updateWafSiteStatusById(WafSite wafSite);

    int updateWafSiteProtectLevelById(WafSite wafSite);
    /**
     * 添加新的WafSite记录
     * @param wafSite 包含要添加的WafSite信息的对象
     * @return 返回受影响的行数，表示插入操作是否成功
     */
    int addWafSite(WafSite wafSite);
}
