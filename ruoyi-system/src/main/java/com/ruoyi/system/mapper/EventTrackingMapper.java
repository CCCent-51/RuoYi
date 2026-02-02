package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.EventTracking;

/**
 * 埋点表Mapper接口
 *
 * @author ruoyi
 * @date 2025-01-18
 */
public interface EventTrackingMapper
{
    /**
     * 查询埋点表
     *
     * @param id 埋点表主键
     * @return 埋点表
     */
    public EventTracking selectEventTrackingById(Long id);

    /**
     * 查询埋点表列表
     *
     * @param eventTracking 埋点表
     * @return 埋点表集合
     */
    public List<EventTracking> selectEventTrackingList(EventTracking eventTracking);

    /**
     * 新增埋点表
     *
     * @param eventTracking 埋点表
     * @return 结果
     */
    public int insertEventTracking(EventTracking eventTracking);
    
    /**
     * 批量新增埋点表
     *
     * @param list 埋点数据列表
     * @return 插入行数
     */
    public int insertEventTrackingBatch(List<EventTracking> list);

    /**
     * 修改埋点表
     *
     * @param eventTracking 埋点表
     * @return 结果
     */
    public int updateEventTracking(EventTracking eventTracking);

    /**
     * 删除埋点表
     *
     * @param id 埋点表主键
     * @return 结果
     */
    public int deleteEventTrackingById(Long id);

    /**
     * 批量删除埋点表
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteEventTrackingByIds(Long[] ids);

    /**
     * 根据用户ID和时间范围查询事件列表（用于指标计算）
     *
     * @param deviceId 设备ID
     * @param uaLinkId 推广链接ID
     * @param startTimeMillis 开始时间（毫秒级时间戳）
     * @param endTimeMillis 结束时间（毫秒级时间戳）
     * @return 事件列表
     */
    public List<EventTracking> selectEventListByUserAndTime(@Param("deviceId") String deviceId,
                                                            @Param("uaLinkId") String uaLinkId,
                                                            @Param("startTimeMillis") Long startTimeMillis,
                                                            @Param("endTimeMillis") Long endTimeMillis,
                                                            @Param("eventTypes") java.util.List<Integer> eventTypes);
}
