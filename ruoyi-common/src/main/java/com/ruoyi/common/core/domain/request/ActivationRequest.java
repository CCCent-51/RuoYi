package com.ruoyi.common.core.domain.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActivationRequest {
    private String activationCode; // 激活码 K
    private String hardwareHash;   // 客户端硬件指纹 H
}