package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.system.domain.QuickApp;
import com.ruoyi.system.mapper.QuickAppMapper;
import com.ruoyi.system.service.IQuickAppService;

@Service
public class QuickAppServiceImpl implements IQuickAppService {

    @Autowired
    private QuickAppMapper quickAppMapper;

    @Override
    public QuickApp selectQuickAppByAppId(Long appId) {
        return quickAppMapper.selectQuickAppByAppId(appId);
    }

    @Override
    public List<QuickApp> selectQuickAppList(QuickApp quickApp) {
        return quickAppMapper.selectQuickAppList(quickApp);
    }

    @Override
    public int insertQuickApp(QuickApp quickApp) {
        return quickAppMapper.insertQuickApp(quickApp);
    }

    @Override
    public int updateQuickApp(QuickApp quickApp) {
        return quickAppMapper.updateQuickApp(quickApp);
    }

    @Override
    public int deleteQuickAppByAppId(Long appId) {
        return quickAppMapper.deleteQuickAppByAppId(appId);
    }

    @Override
    public int deleteQuickAppByAppIds(Long[] appIds) {
        return quickAppMapper.deleteQuickAppByAppIds(appIds);
    }

    @Override
    public boolean checkBundleExists(String appBundle, Long excludeAppId) {
        if (appBundle == null || appBundle.trim().isEmpty()) {
            return false;
        }
        QuickApp existing = quickAppMapper.selectQuickAppByBundle(appBundle);
        if (existing == null) {
            return false;
        }
        if (excludeAppId != null && excludeAppId.equals(existing.getAppId())) {
            return false;
        }
        return true;
    }

    @Override
    public boolean checkBundleShortExists(String appBundleShort, Long excludeAppId) {
        if (appBundleShort == null || appBundleShort.trim().isEmpty()) {
            return false;
        }
        QuickApp existing = quickAppMapper.selectQuickAppByBundleShort(appBundleShort);
        if (existing == null) {
            return false;
        }
        if (excludeAppId != null && excludeAppId.equals(existing.getAppId())) {
            return false;
        }
        return true;
    }
}

