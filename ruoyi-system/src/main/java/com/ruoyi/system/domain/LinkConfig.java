package com.ruoyi.system.domain;

import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import com.alibaba.fastjson2.JSON;
import java.util.List;

/**
 * 链接配置对象 link_config
 * 
 * @author ruoyi
 * @date 2026-01-17
 */
public class LinkConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /** 链接配置ID */
    private Long linkConfigId;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 比例（整数） */
    @Excel(name = "比例", cellType = ColumnType.NUMERIC)
    private Integer ratio;

    /** 屏蔽包名，逗号分隔 */
    @Excel(name = "屏蔽包名")
    private String packageFilter;

    /** 配置条件内容（数据库保存为 JSON 字符串） */
    @Excel(name = "配置条件内容")
    private String conditionContent;

    /** 配置条件内容（对象列表，供业务使用/JSON 反序列化） */
    private List<ConditionItem> conditionContentList;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 创建时间（秒级时间戳） */
    private Long createTimeUnix;

    /** 更新时间（秒级时间戳） */
    private Long updateTimeUnix;

    /** 删除标志 */
    private String delFlag;

    public void setLinkConfigId(Long linkConfigId)
    {
        this.linkConfigId = linkConfigId;
    }

    public Long getLinkConfigId()
    {
        return linkConfigId;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getTitle()
    {
        return title;
    }

    public void setRatio(Integer ratio)
    {
        this.ratio = ratio;
    }

    public Integer getRatio()
    {
        return ratio;
    }

    public void setPackageFilter(String packageFilter)
    {
        this.packageFilter = packageFilter;
    }

    public String getPackageFilter()
    {
        return packageFilter;
    }

    public void setConditionContent(String conditionContent)
    {
        this.conditionContent = conditionContent;
    }

    public String getConditionContent()
    {
        return conditionContent;
    }

    public List<ConditionItem> getConditionContentList()
    {
        if (this.conditionContentList == null && this.conditionContent != null && !this.conditionContent.isEmpty())
        {
            try
            {
                this.conditionContentList = JSON.parseArray(this.conditionContent, ConditionItem.class);
            }
            catch (Exception e)
            {
                // 日志报错
                logger.error("getConditionContentList# Json解析报错,linkConfigId:{}", this.linkConfigId, e);
                return Lists.newArrayList();

            }
        }
        return this.conditionContentList;
    }

    public void setConditionContentList(List<ConditionItem> conditionContentList)
    {
        this.conditionContentList = conditionContentList;
        if (conditionContentList != null)
        {
            this.conditionContent = JSON.toJSONString(conditionContentList);
        }
        else
        {
            this.conditionContent = null;
        }
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public Long getCreateTimeUnix()
    {
        return createTimeUnix;
    }

    public void setCreateTimeUnix(Long createTimeUnix)
    {
        this.createTimeUnix = createTimeUnix;
    }

    public Long getUpdateTimeUnix()
    {
        return updateTimeUnix;
    }

    public void setUpdateTimeUnix(Long updateTimeUnix)
    {
        this.updateTimeUnix = updateTimeUnix;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("linkConfigId", getLinkConfigId())
            .append("title", getTitle())
            .append("ratio", getRatio())
            .append("packageFilter", getPackageFilter())
            .append("conditionContent", getConditionContent())
            .append("remark", getRemark())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTimeUnix", getCreateTimeUnix())
            .append("updateBy", getUpdateBy())
            .append("updateTimeUnix", getUpdateTimeUnix())
            .toString();
    }
}


