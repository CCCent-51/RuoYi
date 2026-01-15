package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.SysLicense;
import org.apache.ibatis.annotations.Param;


public interface LicenseMapper extends BaseMapper<SysLicense> {

    // 根据 CodeData 查找许可证 (K 的数据段)
    SysLicense findByCodeData(@Param("codeData") String codeData);

    void save(SysLicense license);

    SysLicense findById(@Param("licenseId") long licenseId);

    int updateById(SysLicense license);

    SysLicense findActiveByHardwareHash(@Param("hardwareHash") String hardwareHash, @Param("isActive") int isActive);

    int updateByHardwareHash(@Param("hardwareHash") String hardwareHash);
}
