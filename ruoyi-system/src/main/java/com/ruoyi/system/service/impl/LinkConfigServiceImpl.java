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

    @Override
    public LinkConfig selectLinkConfigById(Long linkConfigId)
    {
        return linkConfigMapper.selectLinkConfigById(linkConfigId);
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
        return linkConfigMapper.insertLinkConfig(linkConfig);
    }

    @Override
    public int updateLinkConfig(LinkConfig linkConfig)
    {
        return linkConfigMapper.updateLinkConfig(linkConfig);
    }

    @Override
    public int deleteLinkConfigByIds(Long[] ids)
    {
        return linkConfigMapper.deleteLinkConfigByIds(ids);
    }

    @Override
    public int deleteLinkConfigById(Long linkConfigId)
    {
        return linkConfigMapper.deleteLinkConfigById(linkConfigId);
    }
}


