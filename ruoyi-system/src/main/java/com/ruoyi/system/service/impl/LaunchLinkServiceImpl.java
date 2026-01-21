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
    public List<LaunchLink> selectLaunchLinkList(LaunchLink launchLink)
    {
        return launchLinkMapper.selectLaunchLinkList(launchLink);
    }

    @Override
    public int insertLaunchLink(LaunchLink launchLink)
    {
        return launchLinkMapper.insertLaunchLink(launchLink);
    }

    @Override
    public int updateLaunchLink(LaunchLink launchLink)
    {
        return launchLinkMapper.updateLaunchLink(launchLink);
    }

    @Override
    public int deleteLaunchLinkByIds(Long[] ids)
    {
        return launchLinkMapper.deleteLaunchLinkByIds(ids);
    }

    @Override
    public int deleteLaunchLinkById(Long id)
    {
        return launchLinkMapper.deleteLaunchLinkById(id);
    }
}


