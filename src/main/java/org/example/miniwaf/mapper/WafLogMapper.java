package org.example.miniwaf.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.miniwaf.model.entity.WafLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface WafLogMapper {

    // 添加日志
    int insertLog(WafLog log);

    // 根据ID查询
    WafLog getLogByLogId(@Param("logId") String logId);

    // 分页查询全部
    List<WafLog> getAllLogs(@Param("offset") int offset, @Param("limit") int limit);

    // 多条件分页查询
    /**
     * @Param("siteId") Integer siteId,
    *  @Param("sourceIp") String sourceIp,
    *  @Param("attackType") Integer attackType,
    *  @Param("dangerLevel") Integer dangerLevel,
    *  @Param("startTime") Long startTime,
    *  @Param("endTime") Long endTime,
    *  @Param("offset") int offset,
    *  @Param("limit") int limit
     * */
    List<WafLog> searchLogs(Map<String, Object> params);

    // 统计多条件查询总数（用于分页）
    int countSearchLogs(Map<String, Object> params);

    // 近24小时：按攻击类型分组统计
    List<Map<String, Object>> countByAttackTypeBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

    List<Map<String, Object>> countByDangerLevelBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

/**
 * 查询在指定时间范围内按来源IP统计的访问量Top N记录
 *
 * @param startTime 开始时间，表示查询的起始时间点（时间戳）
 * @param endTime 结束时间，表示查询的结束时间点（时间戳）
 * @param limit 限制返回的记录条数，即Top N中的N值
 * @return 返回一个List集合，其中包含多个Map对象，每个Map代表一条记录
 *         Map中的Key为String类型，Value为Object类型，可以包含IP地址、访问量等信息
 */
    // 近24小时：按来源IP统计 Top N
    List<Map<String, Object>> topSourceIpBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("limit") Integer limit);

    // 近24小时：每小时趋势统计（返回 hourLabel, value）
    List<Map<String, Object>> countPerHourBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

    int countBlockedBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

    int countSevereBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

    int countUniqueSourceIpBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime);

    List<Map<String, Object>> topUriBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime , @Param("limit") Integer limit);

    List<Map<String, Object>> topCityBetween(@Param("startTime") Long startTime, @Param("endTime") Long endTime , @Param("limit") Integer limit);
}

