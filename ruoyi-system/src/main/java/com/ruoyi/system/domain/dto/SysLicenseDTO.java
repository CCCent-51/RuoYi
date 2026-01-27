package com.ruoyi.system.domain.dto;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

@Data
public class SysLicenseDTO extends BaseEntity {
    private Integer isActive;
    private String boundHardwareHash;
}
