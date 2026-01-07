package com.ruoyi.system.domain;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 许可证表 sys_license
 *
 * @author ruoyi
 */
@TableName(value = "sys_license")
public class SysLicense implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** K 的 Data 部分 (Base64编码的元数据) */
    private String codeData;

    /** K 的 Signature 部分 (HMAC签名) */
    private String codeSignature;

    /** 激活截止日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date activationExpiryDate;

    /** 授权时长（天） */
    private Integer durationDays;

    /** 关联的产品ID或版本 */
    private String productId;

    /** 绑定的硬件指纹 H */
    private String boundHardwareHash;

    /** 是否已激活 (0=未激活, 1=已激活) */
    private Integer isActive;

    /** 实际激活日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date activationDate;

    /** Token T 的失效日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date tokenExpiryDate;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 备注 */
    private String remark;

    /** 最大下载量 */
    private Integer maxDownloads;

    /** 剩余下载量 */
    private Integer remainingDownloads;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodeData() {
        return codeData;
    }

    public void setCodeData(String codeData) {
        this.codeData = codeData;
    }

    public String getCodeSignature() {
        return codeSignature;
    }

    public void setCodeSignature(String codeSignature) {
        this.codeSignature = codeSignature;
    }

    public Date getActivationExpiryDate() {
        return activationExpiryDate;
    }

    public void setActivationExpiryDate(Date activationExpiryDate) {
        this.activationExpiryDate = activationExpiryDate;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getBoundHardwareHash() {
        return boundHardwareHash;
    }

    public void setBoundHardwareHash(String boundHardwareHash) {
        this.boundHardwareHash = boundHardwareHash;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public Date getActivationDate() {
        return activationDate;
    }

    public void setActivationDate(Date activationDate) {
        this.activationDate = activationDate;
    }

    public Date getTokenExpiryDate() {
        return tokenExpiryDate;
    }

    public void setTokenExpiryDate(Date tokenExpiryDate) {
        this.tokenExpiryDate = tokenExpiryDate;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getMaxDownloads() {
        return maxDownloads;
    }

    public void setMaxDownloads(Integer maxDownloads) {
        this.maxDownloads = maxDownloads;
    }

    public Integer getRemainingDownloads() {
        return remainingDownloads;
    }

    public void setRemainingDownloads(Integer remainingDownloads) {
        this.remainingDownloads = remainingDownloads;
    }

    @Override
    public String toString() {
        return "SysLicense{" +
                "id=" + id +
                ", codeData='" + codeData + '\'' +
                ", codeSignature='" + codeSignature + '\'' +
                ", activationExpiryDate=" + activationExpiryDate +
                ", durationDays=" + durationDays +
                ", productId='" + productId + '\'' +
                ", boundHardwareHash='" + boundHardwareHash + '\'' +
                ", isActive=" + isActive +
                ", activationDate=" + activationDate +
                ", tokenExpiryDate=" + tokenExpiryDate +
                ", createBy='" + createBy + '\'' +
                ", createTime=" + createTime +
                ", updateBy='" + updateBy + '\'' +
                ", updateTime=" + updateTime +
                ", remark='" + remark + '\'' +
                ", maxDownloads=" + maxDownloads +
                ", remainingDownloads=" + remainingDownloads +
                '}';
    }
}