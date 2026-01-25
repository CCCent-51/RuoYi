package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.LaunchLinkMapper;
import com.ruoyi.system.domain.LaunchLink;
import com.ruoyi.system.service.ILaunchLinkService;

/**
 * 投放链接Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
@Service
public class LaunchLinkServiceImpl implements ILaunchLinkService
{
    @Autowired
    private LaunchLinkMapper launchLinkMapper;
    
    @Autowired
    private com.ruoyi.system.cache.LaunchLinkCache launchLinkCache;
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LaunchLinkServiceImpl.class);

    @Override
    public LaunchLink selectLaunchLinkById(Long id)
    {
        return launchLinkMapper.selectLaunchLinkById(id);
    }

    @Override
    public boolean checkLinkIdExists(String linkId, Long excludeId)
    {
        if (linkId == null || linkId.trim().isEmpty())
        {
            return false;
        }
        LaunchLink found = launchLinkMapper.selectLaunchLinkByLinkId(linkId);
        if (found == null)
        {
            return false;
        }
        if (excludeId == null)
        {
            return true;
        }
        return !found.getId().equals(excludeId);
    }

    @Override
    public Long selectLinkConfigIdByLinkId(String linkId)
    {
        if (linkId == null || linkId.trim().isEmpty())
        {
            return null;
        }
        LaunchLink launchLink = launchLinkMapper.selectLaunchLinkByLinkId(linkId);
        return launchLink != null ? launchLink.getLinkConfigId() : null;
    }

    @Override
    public LaunchLink selectLaunchLinkByLinkIdFromLocalCache(String linkId)
    {
        return launchLinkCache.get(linkId);
    }

    @Override
    public java.util.List<LaunchLink> selectLaunchLinkByLinkIdsFromLocalCache(java.util.List<String> linkIds)
    {
        return launchLinkCache.getAll(linkIds);
    }

    // duplicate removed

    @Override
    public List<LaunchLink> selectLaunchLinkList(LaunchLink launchLink)
    {
        return launchLinkMapper.selectLaunchLinkList(launchLink);
    }

    @Override
    public int insertLaunchLink(LaunchLink launchLink)
    {
        int ret = launchLinkMapper.insertLaunchLink(launchLink);
        // clear cache for this linkId (best-effort; follow requirement: clear after DB write)
        try
        {
            if (launchLink != null && launchLink.getLinkId() != null)
            {
                launchLinkCache.invalidate(launchLink.getLinkId());
            }
        }
        catch (Exception e) { log.error("LaunchLinkServiceImpl.insertLaunchLink# invalidate failed linkId={} msg={}", launchLink != null ? launchLink.getLinkId() : null, e.getMessage(), e); }
        return ret;
    }

    @Override
    public int updateLaunchLink(LaunchLink launchLink)
    {
        int ret = launchLinkMapper.updateLaunchLink(launchLink);
        // clear cache for this linkId (best-effort)
        try
        {
            if (launchLink != null && launchLink.getLinkId() != null)
            {
                launchLinkCache.invalidate(launchLink.getLinkId());
            }
        }
        catch (Exception e) { log.error("LaunchLinkServiceImpl.updateLaunchLink# invalidate failed linkId={} msg={}", launchLink != null ? launchLink.getLinkId() : null, e.getMessage(), e); }
        return ret;
    }

    @Override
    public int deleteLaunchLinkByIds(Long[] ids)
    {
        // gather linkIds for invalidation (best-effort)
        java.util.List<String> linkIds = new java.util.ArrayList<>();
        if (ids != null)
        {
            for (Long id : ids)
            {
                try
                {
                    LaunchLink l = launchLinkMapper.selectLaunchLinkById(id);
                    if (l != null && l.getLinkId() != null) linkIds.add(l.getLinkId());
                }
                catch (Exception e)
                {
                    log.error("LaunchLinkServiceImpl.deleteLaunchLinkByIds# fetch linkId failed id={} msg={}", id, e.getMessage(), e);
                }
            }
        }
        int ret = launchLinkMapper.deleteLaunchLinkByIds(ids);
        // invalidate cache entries (best-effort)
        try { launchLinkCache.invalidateAll(linkIds); } catch (Exception e) { log.error("LaunchLinkServiceImpl.deleteLaunchLinkByIds# invalidateAll failed msg={}", e.getMessage(), e); }
        return ret;
    }

    @Override
    public int deleteLaunchLinkById(Long id)
    {
        String linkId = null;
        try
        {
            LaunchLink l = launchLinkMapper.selectLaunchLinkById(id);
            if (l != null) linkId = l.getLinkId();
        }
        catch (Exception e)
        {
            log.error("LaunchLinkServiceImpl.deleteLaunchLinkById# fetch linkId failed id={} msg={}", id, e.getMessage(), e);
        }
        int ret = launchLinkMapper.deleteLaunchLinkById(id);
        try { if (linkId != null) launchLinkCache.invalidate(linkId); } catch (Exception e) { log.error("LaunchLinkServiceImpl.deleteLaunchLinkById# invalidate failed linkId={} msg={}", linkId, e.getMessage(), e); }
        return ret;
    }
}


