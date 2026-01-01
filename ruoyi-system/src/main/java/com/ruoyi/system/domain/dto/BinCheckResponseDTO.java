package com.ruoyi.system.domain.dto;

import lombok.Data;

/**
 * 银行卡BIN查询响应根DTO
 */
@Data
public class BinCheckResponseDTO {
    private boolean success; // 接口调用是否成功
    private Integer code;    // 响应状态码
    private BinDetailDTO BIN; // BIN核心详情（注意字段名与JSON一致：大写BIN）
}

