package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.AssetDomains;
import com.ruoyi.system.domain.dto.AssetDomainDTO;

import java.util.List;

public interface AssetDomainsMapper extends BaseMapper<AssetDomains> {
    void deleteByAssetId(Long id);

    List<AssetDomainDTO> selectHealthStatusByAssetId(Long assetId);
}
