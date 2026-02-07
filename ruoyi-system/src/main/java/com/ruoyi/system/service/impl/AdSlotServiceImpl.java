package com.ruoyi.system.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.AdSlot;
import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.mapper.AdSlotMapper;
import com.ruoyi.system.mapper.QuickAppMapper;
import com.ruoyi.system.service.IAdSlotService;

/**
 * 广告位 服务层实现
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class AdSlotServiceImpl implements IAdSlotService
{
    @Autowired
    private AdSlotMapper adSlotMapper;

    @Autowired
    private QuickAppMapper quickAppMapper;

    @Override
    public AdSlot selectAdSlotById(Long id) {
        return adSlotMapper.selectAdSlotByAdSlotId(id);
    }


    /**
     * 查询广告位，管理端使用，性能较低，包含很多关联表数据（客户端勿用）
     * 
     * @param id 主键ID
     * @return 广告位信息
     */
    @Override
    public AdSlot selectAdSlotByIdForManagement(Long id)
    {
        AdSlot adSlot = adSlotMapper.selectAdSlotByAdSlotId(id);
        if (adSlot != null && adSlot.getAppId() != null)
        {
            QuickApp quickApp = quickAppMapper.selectQuickAppByAppId(adSlot.getAppId());
            if (quickApp != null)
            {
                adSlot.setAppName(quickApp.getAppName());
                adSlot.setAppBundle(quickApp.getAppBundle());
            }
        }
        return adSlot;
    }



    @Override
    public AdSlot selectAdSlotByAdnSlotId(String adnSlotId) {
        return adSlotMapper.selectAdSlotByAdnSlotId(adnSlotId);
    }


    /**
     * 查询广告位，管理端使用，性能较低，包含很多关联表数据（客户端勿用）
     *
     * @param adnSlotId 联盟广告位ID
     * @return 广告位信息
     */
    @Override
    public AdSlot selectAdSlotByAdnSlotIdForManagement(String adnSlotId)
    {
        AdSlot adSlot = adSlotMapper.selectAdSlotByAdnSlotId(adnSlotId);
        if (adSlot != null && adSlot.getAppId() != null)
        {
            QuickApp quickApp = quickAppMapper.selectQuickAppByAppId(adSlot.getAppId());
            if (quickApp != null)
            {
                adSlot.setAppName(quickApp.getAppName());
                adSlot.setAppBundle(quickApp.getAppBundle());
            }
        }
        return adSlot;
    }

    @Override
    public List<AdSlot> selectAdSlotList(AdSlot adSlot) {
        return adSlotMapper.selectAdSlotList(adSlot);
    }

    /**
     * 查询广告位列表，管理端使用，性能较低，包含很多关联表数据（客户端勿用）
     * 
     * @param adSlot 广告位信息
     * @return 广告位集合
     */
    @Override
    public List<AdSlot> selectAdSlotListForManagement(AdSlot adSlot)
    {
        List<AdSlot> list = adSlotMapper.selectAdSlotList(adSlot);
        if (list != null && !list.isEmpty())
        {
            Set<Long> appIds = list.stream()
                    .map(AdSlot::getAppId)
                    .filter(appId -> appId != null)
                    .collect(Collectors.toSet());

            if (!appIds.isEmpty())
            {
                List<QuickApp> quickApps = quickAppMapper.selectQuickAppByAppIds(new ArrayList<>(appIds));
                Map<Long, QuickApp> appMap = quickApps.stream()
                        .collect(Collectors.toMap(QuickApp::getAppId, app -> app, (a, b) -> a));

                for (AdSlot item : list)
                {
                    QuickApp app = appMap.get(item.getAppId());
                    if (app != null)
                    {
                        item.setAppName(app.getAppName());
                        item.setAppBundle(app.getAppBundle());
                    }
                }
            }
        }
        return list;
    }

    /**
     * 新增广告位
     * 
     * @param adSlot 广告位信息
     * @return 结果
     */
    @Override
    public int insertAdSlot(AdSlot adSlot)
    {
        return adSlotMapper.insertAdSlot(adSlot);
    }

    /**
     * 修改广告位
     * 
     * @param adSlot 广告位信息
     * @return 结果
     */
    @Override
    public int updateAdSlot(AdSlot adSlot)
    {
        return adSlotMapper.updateAdSlot(adSlot);
    }

    /**
     * 批量删除广告位（软删除）
     * 
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    @Override
    public int deleteAdSlotByIds(Long[] ids)
    {
        return adSlotMapper.deleteAdSlotByIds(ids);
    }

    /**
     * 删除广告位信息（软删除）
     * 
     * @param id 主键ID
     * @return 结果
     */
    @Override
    public int deleteAdSlotById(Long id)
    {
        return adSlotMapper.deleteAdSlotById(id);
    }

    /**
     * 检查联盟广告位ID是否已存在（用于验证唯一性）
     *
     * @param adnSlotId 联盟广告位ID
     * @param excludeId 排除的主键ID（用于更新时排除自身）
     * @return 如果已存在返回true，否则返回false
     */
    @Override
    public boolean checkAdnSlotIdExists(String adnSlotId, Long excludeId)
    {
        AdSlot existing = adSlotMapper.selectAdSlotByAdnSlotId(adnSlotId);
        if (existing == null)
        {
            return false;
        }
        // 如果指定了排除的主键ID，且查询到的主键ID与之相同，则不认为是重复
        if (excludeId != null && existing.getAdSlotId().equals(excludeId))
        {
            return false;
        }
        return true;
    }
}

