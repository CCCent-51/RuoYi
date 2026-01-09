package com.ruoyi.system.service;

import com.ruoyi.system.domain.dto.AssetDomainDTO;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import java.util.List;
import java.util.Map;

public interface UserAssetService {
    Map<String, Object> getInstalledAssets(int page, int size, String query, Integer deployStatus, Integer marketStatus);
    boolean updateAssetConfig(UserAssetDTO data);
    boolean installSource(Integer marketId, String hardwareHash);
    boolean deleteAsset(Long id);
    List<AssetDomainDTO> getDomainHealth(Long assetId);
    /**
     * 根据ID获取资产配置详情
     */
    UserAssetDTO getAssetConfig(Long id);
}