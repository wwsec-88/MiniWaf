package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.WafIp;

import java.util.List;
import java.util.Map;

@Mapper
public interface WafIpMapper {
    int insertWafIp(WafIp wafIp);
    int updateWafIp(WafIp wafIp);
    int deleteWafIpById(int id);
    List<WafIp> findEnabledByListType(@Param("siteId") Integer siteId, @Param("listType") Integer listType);
    WafIp findById(int id);
    List<WafIp> findAll(Map<String,Object> params);
    int findAllCount(Map<String,Object> params);
}
