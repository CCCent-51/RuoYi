package com.ruoyi.system.domain;

import java.io.Serializable;
import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;

/**
 * 素材配置关联对象 material_config_relation
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public class MaterialConfigRelation implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @Excel(name = "关联ID", cellType = ColumnType.NUMERIC)
    private Integer relationId;

    /** 配置ID */
    @Excel(name = "配置ID", cellType = ColumnType.NUMERIC)
    private Integer configId;

    /** 素材ID */
    @Excel(name = "素材ID", cellType = ColumnType.NUMERIC)
    private Integer materialId;

    /** 关联类型（0背景图片 1弹窗图片） */
    @Excel(name = "关联类型", readConverterExp = "0=背景图片,1=弹窗图片")
    private String relationType;

    /** 排序顺序 */
    @Excel(name = "排序顺序", cellType = ColumnType.NUMERIC)
    private Integer sortOrder;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public void setRelationId(Integer relationId) 
    {
        this.relationId = relationId;
    }

    public Integer getRelationId() 
    {
        return relationId;
    }

    public void setConfigId(Integer configId) 
    {
        this.configId = configId;
    }

    public Integer getConfigId() 
    {
        return configId;
    }

    public void setMaterialId(Integer materialId) 
    {
        this.materialId = materialId;
    }

    public Integer getMaterialId() 
    {
        return materialId;
    }

    public void setRelationType(String relationType) 
    {
        this.relationType = relationType;
    }

    public String getRelationType() 
    {
        return relationType;
    }

    public void setSortOrder(Integer sortOrder) 
    {
        this.sortOrder = sortOrder;
    }

    public Integer getSortOrder() 
    {
        return sortOrder;
    }

    public void setCreateBy(String createBy) 
    {
        this.createBy = createBy;
    }

    public String getCreateBy() 
    {
        return createBy;
    }

    public void setCreateTime(Date createTime) 
    {
        this.createTime = createTime;
    }

    public Date getCreateTime() 
    {
        return createTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("relationId", getRelationId())
            .append("configId", getConfigId())
            .append("materialId", getMaterialId())
            .append("relationType", getRelationType())
            .append("sortOrder", getSortOrder())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .toString();
    }
}

