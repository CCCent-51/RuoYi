package com.ruoyi.system.domain.dto;

import lombok.Data;

@Data
public class SysLicenseDTO {
    private Integer pageNum;
    private Integer pageSize;
    private Integer isActive;
    private String boundHardwareHash;
}
