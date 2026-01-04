package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.dto.TrackDataDTO;
import com.ruoyi.system.domain.dto.TrackQueryDTO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 追踪数据Mapper接口
 * 功能：分页查询、计数、删除数据
 */
public interface TrackDataMapper {
    /**
     * 分页查询追踪数据（关联user_session、page_access_link、page_history_data、business_latest_summary四张表）
     * @param query 查询条件
     * @return 追踪数据列表
     */
    List<TrackDataDTO> queryTrackData(@Param("query") TrackQueryDTO query);

    /**
     * 查询符合条件的追踪数据总条数（用于分页计算总页数）
     * @param query 查询条件
     * @return 总条数
     */
    Long countTrackData(@Param("query") TrackQueryDTO query);

    /**
     * 清空所有用户会话数据（级联删除关联表数据）
     */
    void deleteAllUserSession();

    /**
     * 批量删除用户会话数据（按会话ID列表）
     * @param sessionIds 会话ID列表
     */
    void deleteUserSessionByIds(@Param("list") List<String> sessionIds);

    /**
     * 统计每日访问量
     */
    List<Map<String, Object>> getAccessTrend(@Param("startTime") LocalDateTime startTime);

    /**
     * 统计每日上鱼量
     */
    List<Map<String, Object>> getFishTrend(@Param("startTime") LocalDateTime startTime);
}