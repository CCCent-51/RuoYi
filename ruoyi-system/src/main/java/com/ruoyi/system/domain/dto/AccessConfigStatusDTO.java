package com.ruoyi.system.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 域名配置状态更新DTO
 */
@Data
public class AccessConfigStatusDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 配置ID（必填） */
    @NotNull(message = "配置ID不能为空")
    private Long id;

    /** 目标状态（1=启用，0=禁用，必填） */
    @NotNull(message = "目标状态不能为空")
    private Integer status;
}