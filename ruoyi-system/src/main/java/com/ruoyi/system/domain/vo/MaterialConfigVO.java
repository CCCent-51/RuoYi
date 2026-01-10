package com.ruoyi.system.domain.vo;


import java.util.List;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.enums.ManufacturerType;
import com.ruoyi.system.domain.MaterialConfig;
import com.ruoyi.system.domain.MaterialPool;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 素材配置VO对象（用于返回配置详情时，包含关联的素材列表）
 *
 * @author ruoyi
 * @date 2025-01-01
 */
@ApiModel(value = "MaterialConfigVO", description = "素材配置VO对象")
public class MaterialConfigVO extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 配置ID */
    @ApiModelProperty("配置ID")
    private Integer configId;

    /** 包名类型（1:应用、9:其他等） */
    @ApiModelProperty("包名类型（1:应用、9:其他等）")
    private String packageType;

    /** 所属包名 */
    @ApiModelProperty("所属包名")
    private String packageName;

    /** 厂商（1：荣耀，2：VIVO，3：华为，4：OPPO，5：小米） */
    @ApiModelProperty("厂商（1：荣耀，2：VIVO，3：华为，4：OPPO，5：小米）")
    private Integer manufacturer;

    /** 渠道 */
    @ApiModelProperty("渠道")
    private String channel;

    /** 状态（0正常 1停用） */
    @ApiModelProperty("状态（0正常 1停用）")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    private String delFlag;

    /** 背景图片列表 */
    @ApiModelProperty("背景图片列表")
    private List<MaterialPool> backgroundMaterials;

    /** 弹窗图片列表 */
    @ApiModelProperty("弹窗图片列表")
    private List<MaterialPool> popupMaterials;

    public MaterialConfigVO()
    {
    }

    /**
     * 从MaterialConfig对象构造
     * 
     * @param config 素材配置对象
     */
    public MaterialConfigVO(MaterialConfig config)
    {
        if (config != null)
        {
            this.configId = config.getConfigId();
            this.packageType = config.getPackageType();
            this.packageName = config.getPackageName();
            this.manufacturer = config.getManufacturer();
            this.channel = config.getChannel();
            this.status = config.getStatus();
            this.delFlag = config.getDelFlag();
            this.setCreateBy(config.getCreateBy());
            this.setCreateTime(config.getCreateTime());
            this.setUpdateBy(config.getUpdateBy());
            this.setUpdateTime(config.getUpdateTime());
            this.setRemark(config.getRemark());
        }
    }

    public Integer getConfigId()
    {
        return configId;
    }

    public void setConfigId(Integer configId)
    {
        this.configId = configId;
    }

    public String getPackageType()
    {
        return packageType;
    }

    public void setPackageType(String packageType)
    {
        this.packageType = packageType;
    }

    public String getPackageName()
    {
        return packageName;
    }

    public void setPackageName(String packageName)
    {
        this.packageName = packageName;
    }

    public Integer getManufacturer()
    {
        return manufacturer;
    }

    public void setManufacturer(Integer manufacturer)
    {
        this.manufacturer = manufacturer;
    }

    /**
     * 获取厂商名称
     *
     * @return 厂商名称
     */
    public String getManufacturerName()
    {
        if (manufacturer == null)
        {
            return null;
        }
        return ManufacturerType.getNameByCode(String.valueOf(manufacturer));
    }

    public String getChannel()
    {
        return channel;
    }

    public void setChannel(String channel)
    {
        this.channel = channel;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public List<MaterialPool> getBackgroundMaterials()
    {
        return backgroundMaterials;
    }

    public void setBackgroundMaterials(List<MaterialPool> backgroundMaterials)
    {
        this.backgroundMaterials = backgroundMaterials;
    }

    public List<MaterialPool> getPopupMaterials()
    {
        return popupMaterials;
    }

    public void setPopupMaterials(List<MaterialPool> popupMaterials)
    {
        this.popupMaterials = popupMaterials;
    }

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("MaterialConfigVO{");
        sb.append("configId=").append(configId);
        sb.append(", packageType='").append(packageType).append('\'');
        sb.append(", packageName='").append(packageName).append('\'');
        sb.append(", manufacturer='").append(manufacturer).append('\'');
        sb.append(", channel='").append(channel).append('\'');
        sb.append(", status='").append(status).append('\'');
        sb.append(", delFlag='").append(delFlag).append('\'');
        sb.append(", createBy='").append(getCreateBy()).append('\'');
        sb.append(", createTime=").append(getCreateTime());
        sb.append(", updateBy='").append(getUpdateBy()).append('\'');
        sb.append(", updateTime=").append(getUpdateTime());
        sb.append(", remark='").append(getRemark()).append('\'');
        sb.append(", backgroundMaterials=").append(backgroundMaterials != null ? backgroundMaterials.size() : 0).append(" items");
        sb.append(", popupMaterials=").append(popupMaterials != null ? popupMaterials.size() : 0).append(" items");
        sb.append('}');
        return sb.toString();
    }
}

