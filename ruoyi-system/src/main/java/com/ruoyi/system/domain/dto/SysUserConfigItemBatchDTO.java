package com.ruoyi.system.domain.dto;

import com.ruoyi.system.domain.SysUserConfigItem;
import lombok.Data;
import java.util.List;

/**
 * 配置项批量操作DTO
 */
@Data
public class SysUserConfigItemBatchDTO {
    /** 主表ID */
    private Long configMainId;

    /** 配置项列表 */
    private List<SysUserConfigItem> itemList;
}