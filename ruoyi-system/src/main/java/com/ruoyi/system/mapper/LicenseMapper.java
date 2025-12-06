package com.ruoyi.system.mapper;

import com.ruoyi.common.core.domain.SysLicense;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface LicenseMapper {

    // 根据 CodeData 查找许可证 (K 的数据段)
    SysLicense findByCodeData(@Param("codeData") String codeData);

    void save(SysLicense license);

    SysLicense findById(@Param("licenseId") long licenseId);

    void updateById(SysLicense license);

    SysLicense findActiveByHardwareHash(@Param("hardwareHash") String hardwareHash, @Param("isActive") int isActive);
}
