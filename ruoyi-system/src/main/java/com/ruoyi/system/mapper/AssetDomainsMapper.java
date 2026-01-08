package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.AssetDomains;

import java.util.List;
import java.util.Map;

public interface AssetDomainsMapper extends BaseMapper<AssetDomains> {
    void deleteByAssetId(Long id);

    List<Map<String, Object>> selectHealthStatusByAssetId(Integer assetId);
}
