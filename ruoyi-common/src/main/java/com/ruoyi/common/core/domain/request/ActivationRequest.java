package com.ruoyi.common.core.domain.request;

import org.springframework.beans.factory.annotation.Required;

public class ActivationRequest {
    private String activationCode; // 激活码 K
    private String hardwareHash;   // 客户端硬件指纹 H

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

    public String getHardwareHash() {
        return hardwareHash;
    }

    public void setHardwareHash(String hardwareHash) {
        this.hardwareHash = hardwareHash;
    }
}