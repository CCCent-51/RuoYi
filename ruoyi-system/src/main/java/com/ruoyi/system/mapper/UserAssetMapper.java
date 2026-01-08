package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserAssetMapper extends BaseMapper<UserAsset> {
    // 列表查询（含联表）
    List<UserAssetDTO> selectInstalledAssets(@Param("query") String query);

    // 基础操作
    int insert(UserAsset userAssets);
    int updateById(UserAsset userAssets);

    // 关联删除
    int deleteSslLogsByAssetId(Long assetId);
    int deleteCapturedDataByAssetId(Long assetId);
}