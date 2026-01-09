package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.DeployLog;
import org.apache.ibatis.annotations.Param;

public interface DeployLogMapper extends BaseMapper<DeployLog> {
    DeployLog selectLatestByAssetId(@Param("assetId") Long assetId);
}
