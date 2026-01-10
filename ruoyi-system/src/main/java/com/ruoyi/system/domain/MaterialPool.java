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

    /** 素材地址（图片URL） */
    @ApiModelProperty("素材地址（图片URL）")
    @Excel(name = "素材地址")
    private String materialUrl;

    /** 删除标志（0代表存在 2代表删除） */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    private String delFlag;

    public void setMaterialId(Integer materialId) 
    {
        this.materialId = materialId;
    }

    public Integer getMaterialId() 
    {
        return materialId;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setMaterialType(String materialType) 
    {
        this.materialType = materialType;
    }

    public String getMaterialType() 
    {
        return materialType;
    }

    public void setMaterialUrl(String materialUrl) 
    {
        this.materialUrl = materialUrl;
    }

    public String getMaterialUrl() 
    {
        return materialUrl;
    }

    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("materialId", getMaterialId())
            .append("title", getTitle())
            .append("materialType", getMaterialType())
            .append("materialUrl", getMaterialUrl())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}

