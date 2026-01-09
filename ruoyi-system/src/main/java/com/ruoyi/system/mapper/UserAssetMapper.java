package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.UserAsset;
import com.ruoyi.system.domain.dto.UserAssetDTO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserAssetMapper extends BaseMapper<UserAsset> {

    // 列表查询（含联表）
    List<UserAssetDTO> selectInstalledAssets(@Param("query") String query,
                                             @Param("deployStatus") Integer deployStatus,
                                             @Param("marketStatus") Integer marketStatus,
                                             @Param("orderBy") String orderBy);

    // 基础操作
    int insert(UserAsset userAssets);
    int updateById(UserAsset userAssets);

    // 关联删除
    int deleteSslLogsByAssetId(Long assetId);
    int deleteCapturedDataByAssetId(Long assetId);

    /**
     * 根据ID查询单个资产详情
     */
    UserAssetDTO selectById(Long id);

    UserAsset selectAssetsById(Long assetId);

    // 新增：部署相关方法
    List<UserAssetDTO> selectByDeployStatus(@Param("deployStatus") Integer deployStatus);

    List<UserAssetDTO> selectByMarketStatus(@Param("marketStatus") Integer marketStatus);

    int updateDeployStatus(@Param("assetId") Long assetId,
                           @Param("deployStatus") Integer deployStatus,
                           @Param("deployPath") String deployPath,
                           @Param("lastDeployTime") java.util.Date lastDeployTime,
                           @Param("title") String title,
                           @Param("deployLog") String deployLog);

    int batchUpdateDeployStatus(@Param("assetIds") List<Long> assetIds,
                                @Param("deployStatus") Integer deployStatus);
}