package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.miniwaf.model.entity.WafCcTracker;

import java.util.List;
import java.util.Map;

@Mapper
public interface WafCcTrackerMapper {

    WafCcTracker selectBySiteAndIp(@Param("siteId") Integer siteId,@Param("ip") String ip,@Param("windowStart") Long windowStart);

    List<WafCcTracker> getCcTrackers(Map<String, Object> params);

    WafCcTracker selectById(Integer id);

    int getCcTrackerCount(Map<String, Object> params);


    int deleteById(Integer id);

    int insert(WafCcTracker tracker);

    int update(WafCcTracker tracker);

    List<WafCcTracker> findBlockedIps();

    int clearTimeOut();
}
