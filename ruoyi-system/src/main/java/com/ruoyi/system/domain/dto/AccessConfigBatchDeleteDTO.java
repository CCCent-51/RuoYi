package com.ruoyi.system.domain.dto;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 域名配置批量删除DTO
 */
@Data
public class AccessConfigBatchDeleteDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 配置ID列表（必填，非空） */
    @NotEmpty(message = "请选择要删除的配置")
    private List<Long> ids;
}