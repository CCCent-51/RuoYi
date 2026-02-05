package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 素材池对象 material_pool
 *
 * @author ruoyi
 * @date 2025-01-01
 */
@ApiModel(value = "MaterialPool", description = "素材池对象")
public class MaterialPool extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 素材ID */
    @ApiModelProperty("素材ID")
    @Excel(name = "素材ID", cellType = ColumnType.NUMERIC)
    private Integer materialId;

    /** 素材标题 */
    @ApiModelProperty("素材标题")
    @Excel(name = "素材标题")
    private String title;

    /** 素材类型（0背景 1弹窗） */
    @ApiModelProperty("素材类型（0背景 1弹窗）")
    @Excel(name = "素材类型", readConverterExp = "0=背景,1=弹窗")
    private String materialType;

    /** 素材访问URL（OSS 公开地址） */
    @ApiModelProperty("素材访问URL（OSS 公开地址）")
    @Excel(name = "素材URL")
    private String materialUrl;

    /** OSS 桶名 */
    @ApiModelProperty("OSS 桶名")
    @Excel(name = "OSS桶名")
    private String ossBucket;

    /** OSS 对象Key */
    @ApiModelProperty("OSS 对象Key")
    @Excel(name = "OSS对象Key")
    private String ossObject;

    /** 文件大小 */
    @ApiModelProperty("文件大小(Byte)")
    @Excel(name = "文件大小(Byte)", cellType = ColumnType.NUMERIC)
    private Integer fileSize;

    /** 是否有效（1有效 null删除） */
    @ApiModelProperty("是否有效（1有效 null删除）")
    private Integer valid;

    public Integer getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Integer materialId) {
        this.materialId = materialId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMaterialType() {
        return materialType;
    }

    public void setMaterialType(String materialType) {
        this.materialType = materialType;
    }

    public String getMaterialUrl() {
        return materialUrl;
    }

    public void setMaterialUrl(String materialUrl) {
        this.materialUrl = materialUrl;
    }

    public String getOssBucket() {
        return ossBucket;
    }

    public void setOssBucket(String ossBucket) {
        this.ossBucket = ossBucket;
    }

    public String getOssObject() {
        return ossObject;
    }

    public void setOssObject(String ossObject) {
        this.ossObject = ossObject;
    }

    public Integer getFileSize() {
        return fileSize;
    }

    public void setFileSize(Integer fileSize) {
        this.fileSize = fileSize;
    }

    public Integer getValid() {
        return valid;
    }

    public void setValid(Integer valid) {
        this.valid = valid;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("materialId", getMaterialId())
                .append("title", getTitle())
                .append("materialType", getMaterialType())
                .append("materialUrl", getMaterialUrl())
                .append("ossBucket", getOssBucket())
                .append("ossObject", getOssObject())
                .append("fileSize", getFileSize())
                .append("valid", getValid())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
