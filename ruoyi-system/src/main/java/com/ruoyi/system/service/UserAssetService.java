package com.ruoyi.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.system.domain.UserAsset;

import java.util.Map;

public interface UserAssetService {
    IPage<UserAsset> getInstalledAssets(int page, int size, String query);
    boolean updateAssetConfig(Integer id, UserAsset data);
    boolean installSource(Integer marketId);
    boolean deleteAsset(Integer id);
    Map<String, Object> getDomainHealth(Integer id);
}