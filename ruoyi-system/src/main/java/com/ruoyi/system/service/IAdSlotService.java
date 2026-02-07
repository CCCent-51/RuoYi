package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AdSlot;

/**
 * 广告位Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IAdSlotService
{
    /**
     * 查询广告位,管理端使用，性能较低，包含很多关联表数据（客户端勿用）
     * 
     * @param id 主键ID
     * @return 广告位信息
     */
    AdSlot selectAdSlotByIdForManagement(Long id);

    /**
     * 查询广告位，单纯的广告位数据
     *
     * @param id 主键ID
     * @return 广告位信息
     */
    AdSlot selectAdSlotById(Long id);

    /**
     * 查询广告位，管理端使用，性能较低，包含很多关联表数据（客户端勿用）
     *
     * @param adnSlotId 联盟广告位ID
     * @return 广告位信息
     */
    AdSlot selectAdSlotByAdnSlotIdForManagement(String adnSlotId);

    /**
     * 查询广告位，单纯的广告位数据
     *
     * @param adnSlotId 联盟广告位ID
     * @return 广告位信息
     */
    AdSlot selectAdSlotByAdnSlotId(String adnSlotId);

    /**
     * 查询广告位列表，管理端使用，性能较低，包含很多关联表数据（客户勿误用）
     * 
     * @param adSlot 广告位
     * @return 广告位集合
     */
    List<AdSlot> selectAdSlotListForManagement(AdSlot adSlot);

    /**
     * 查询广告位列表，单纯的广告位数据
     *
     * @param adSlot 广告位
     * @return 广告位集合
     */
    List<AdSlot> selectAdSlotList(AdSlot adSlot);

    /**
     * 新增广告位
     * 
     * @param adSlot 广告位
     * @return 结果
     */
    int insertAdSlot(AdSlot adSlot);

    /**
     * 修改广告位
     * 
     * @param adSlot 广告位
     * @return 结果
     */
    int updateAdSlot(AdSlot adSlot);

    /**
     * 批量删除广告位（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    int deleteAdSlotByIds(Long[] ids);

    /**
     * 删除广告位信息（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    int deleteAdSlotById(Long id);

    /**
     * 检查联盟广告位ID是否已存在（用于唯一性验证）
     *
     * @param adnSlotId 联盟广告位ID
     * @param excludeId 排除的主键ID（用于修改时排除自身）
     * @return 如果已存在返回true，否则返回false
     */
    boolean checkAdnSlotIdExists(String adnSlotId, Long excludeId);
}

