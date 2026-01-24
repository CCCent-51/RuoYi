package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.EventTrackingMapper;
import com.ruoyi.system.domain.EventTracking;
import com.ruoyi.system.service.IEventTrackingService;

/**
 * 埋点表服务实现
 *
 * @author ruoyi
 * @date 2025-01-18
 */
@Service
public class EventTrackingServiceImpl implements IEventTrackingService
{
    @Autowired
    private EventTrackingMapper eventTrackingMapper;

    /**
     * 查询埋点表
     *
     * @param id 埋点表主键
     * @return 埋点表
     */
    @Override
    public EventTracking selectEventTrackingById(Long id)
    {
        return eventTrackingMapper.selectEventTrackingById(id);
    }

    /**
     * 查询埋点表列表
     *
     * @param eventTracking 埋点表
     * @return 埋点表
     */
    @Override
    public List<EventTracking> selectEventTrackingList(EventTracking eventTracking)
    {
        return eventTrackingMapper.selectEventTrackingList(eventTracking);
    }

    /**
     * 新增埋点表
     *
     * @param eventTracking 埋点表
     * @return 结果
     */
    @Override
    public int insertEventTracking(EventTracking eventTracking)
    {
        return eventTrackingMapper.insertEventTracking(eventTracking);
    }

    /**
     * 批量插入埋点数据
     */
    @Override
    public int insertEventTrackingBatch(java.util.List<EventTracking> list)
    {
        if (list == null || list.isEmpty())
        {
            return 0;
        }
        return eventTrackingMapper.insertEventTrackingBatch(list);
    }

    /**
     * 修改埋点表
     *
     * @param eventTracking 埋点表
     * @return 结果
     */
    @Override
    public int updateEventTracking(EventTracking eventTracking)
    {
        return eventTrackingMapper.updateEventTracking(eventTracking);
    }

    /**
     * 批量删除埋点表
     *
     * @param ids 需要删除的埋点表主键
     * @return 结果
     */
    @Override
    public int deleteEventTrackingByIds(Long[] ids)
    {
        return eventTrackingMapper.deleteEventTrackingByIds(ids);
    }

    /**
     * 删除埋点表信息
     *
     * @param id 埋点表主键
     * @return 结果
     */
    @Override
    public int deleteEventTrackingById(Long id)
    {
        return eventTrackingMapper.deleteEventTrackingById(id);
    }

    /**
     * 根据用户ID和时间范围查询事件列表（用于指标计算）
     *
     * @param deviceId 设备ID
     * @param uaLinkId 推广链接ID
     * @param startTime 开始时间（秒级时间戳）
     * @param endTime 结束时间（秒级时间戳）
     * @return 事件列表
     */
    @Override
    public List<EventTracking> selectEventListByUserAndTime(String deviceId, String uaLinkId, Long startTimeMillis, Long endTimeMillis, java.util.List<Integer> eventTypes)
    {
        return eventTrackingMapper.selectEventListByUserAndTime(deviceId, uaLinkId, startTimeMillis, endTimeMillis, eventTypes);
    }
}
