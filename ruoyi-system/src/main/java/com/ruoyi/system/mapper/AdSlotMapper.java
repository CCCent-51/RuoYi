package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.AdSlot;

/**
 * 广告位Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface AdSlotMapper
{
    /**
     * 查询广告位
     *
     * @param adSlotId 广告位ID
     * @return 广告位信息
     */
    AdSlot selectAdSlotByAdSlotId(Long adSlotId);

    /**
     * 查询广告位
     *
     * @param adnSlotId 联盟广告位ID
     * @return 广告位信息
     */
    AdSlot selectAdSlotByAdnSlotId(String adnSlotId);

    /**
     * 查询广告位列表
     * 
     * @param adSlot 广告位查询条件
     * @return 广告位集合
     */
    List<AdSlot> selectAdSlotList(AdSlot adSlot);

    /**
     * 新增广告位
     * 
     * @param adSlot 广告位信息
     * @return 结果
     */
    int insertAdSlot(AdSlot adSlot);

    /**
     * 修改广告位
     * 
     * @param adSlot 广告位信息
     * @return 结果
     */
    int updateAdSlot(AdSlot adSlot);

    /**
     * 删除广告位（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteAdSlotById(Long id);

    /**
     * 批量删除广告位（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteAdSlotByIds(Long[] ids);
}

