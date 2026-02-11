package com.ruoyi.system.domain.vo;

import com.ruoyi.system.domain.AdMatchStrategyConfig;

/**
 * 广告匹配策略显示对象
 */
public class AdMatchStrategyConfigVO extends AdMatchStrategyConfig {
    /** 广告顺序配置名称 */
    private String configName;

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }
}
