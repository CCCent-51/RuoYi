package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.LinkConfigMapper;
import com.ruoyi.system.domain.LinkConfig;
import com.ruoyi.system.service.ILinkConfigService;

/**
 * 链接配置Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
@Service
public class LinkConfigServiceImpl implements ILinkConfigService
{
    @Autowired
    private LinkConfigMapper linkConfigMapper;
    
    @Autowired
    private com.ruoyi.system.cache.LinkConfigCache linkConfigCache;
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LinkConfigServiceImpl.class);

    @Override
    public LinkConfig selectLinkConfigById(Long linkConfigId)
    {
        return linkConfigMapper.selectLinkConfigById(linkConfigId);
    }

    /**
     * 从本地缓存读取 LinkConfig（read-through）
     */
    public LinkConfig selectLinkConfigByIdFromLocalCache(Long linkConfigId)
    {
        return linkConfigCache.get(linkConfigId);
    }

    @Override
    public java.util.List<LinkConfig> selectLinkConfigByIdsFromLocalCache(java.util.List<Long> ids)
    {
        return linkConfigCache.getAll(ids);
    }

    @Override
    public List<LinkConfig> selectLinkConfigList(LinkConfig linkConfig)
    {
        return linkConfigMapper.selectLinkConfigList(linkConfig);
    }

    @Override
    public LinkConfig selectMinIdConfig()
    {
        return linkConfigMapper.selectMinIdConfig();
    }

    @Override
    public int insertLinkConfig(LinkConfig linkConfig)
    {
        int ret = linkConfigMapper.insertLinkConfig(linkConfig);
        // invalidate to ensure future reads fetch latest (best-effort)
        try {
            linkConfigCache.invalidate(linkConfig.getLinkConfigId());
        } catch (Exception e) {
            log.error("LinkConfigServiceImpl.insertLinkConfig# invalidate failed id={} msg={}", linkConfig.getLinkConfigId(), e.getMessage(), e);
        }
        return ret;
    }

    @Override
    public int updateLinkConfig(LinkConfig linkConfig)
    {
        int ret = linkConfigMapper.updateLinkConfig(linkConfig);
        // best-effort invalidate after write
        try {
            linkConfigCache.invalidate(linkConfig.getLinkConfigId());
        } catch (Exception e) {
            log.error("LinkConfigServiceImpl.updateLinkConfig# invalidate failed id={} msg={}", linkConfig.getLinkConfigId(), e.getMessage(), e);
        }
        return ret;
    }

    @Override
    public int deleteLinkConfigByIds(Long[] ids)
    {
        int ret = linkConfigMapper.deleteLinkConfigByIds(ids);
        // invalidate deleted ids
        try {
            if (ids != null) {
                java.util.List<Long> list = new java.util.ArrayList<>();
                for (Long id : ids) list.add(id);
                linkConfigCache.invalidateAll(list);
            }
        } catch (Exception e) {
            log.error("LinkConfigServiceImpl.deleteLinkConfigByIds# invalidateAll failed ids={} msg={}", ids, e.getMessage(), e);
        }
        return ret;
    }

    @Override
    public int deleteLinkConfigById(Long linkConfigId)
    {
        int ret = linkConfigMapper.deleteLinkConfigById(linkConfigId);
        try {
            linkConfigCache.invalidate(linkConfigId);
        } catch (Exception e) {
            log.error("LinkConfigServiceImpl.deleteLinkConfigById# invalidate failed id={} msg={}", linkConfigId, e.getMessage(), e);
        }
        return ret;
    }
}


