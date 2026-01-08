package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import java.util.List;
import java.util.Map;

public interface UserAssetService {
    Map<String, Object> getInstalledAssets(int page, int size, String query);
    boolean updateAssetConfig(UserAssetDTO data);
    boolean installSource(Integer marketId);
    boolean deleteAsset(Long id);
    List<Map<String, Object>> getDomainHealth(Integer assetId);
}