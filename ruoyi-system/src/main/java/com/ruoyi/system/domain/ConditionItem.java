package com.ruoyi.system.domain;

import java.io.Serializable;

/**
 * 配置条件内容单项
 */
public class ConditionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer exposure;
    private Integer click;
    /**
     * 最大Ecpm，单位为：分
     */
    private Integer maxEcpm;
    /**
     * 平均Ecpm，单位为：分
     */
    private Integer avgEcpm;
    /**
     * ARPU，单位为：分
     */
    private Integer arpu;

    public Integer getExposure() {
        return exposure;
    }

    public void setExposure(Integer exposure) {
        this.exposure = exposure;
    }

    public Integer getClick() {
        return click;
    }

    public void setClick(Integer click) {
        this.click = click;
    }

    public Integer getMaxEcpm() {
        return maxEcpm;
    }

    public void setMaxEcpm(Integer maxEcpm) {
        this.maxEcpm = maxEcpm;
    }

    public Integer getAvgEcpm() {
        return avgEcpm;
    }

    public void setAvgEcpm(Integer avgEcpm) {
        this.avgEcpm = avgEcpm;
    }

    public Integer getArpu() {
        return arpu;
    }

    public void setArpu(Integer arpu) {
        this.arpu = arpu;
    }
}


