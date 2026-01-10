package com.ruoyi.system.domain.vo;

import java.util.List;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 广告顺序配置VO对象（用于返回广告顺序配置的排序结果）
 *
 * @author ruoyi
 * @date 2025-01-01
 */
@ApiModel(value = "AdOrderConfigVO", description = "广告顺序配置VO对象")
public class AdOrderConfigVO
{
    private static final long serialVersionUID = 1L;

    /** 排好序的广告位ID */
    @ApiModelProperty("排好序的广告位ID")
    private List<Long> sortedAdSlotIds;

    public AdOrderConfigVO()
    {
    }

    public List<Long> getSortedAdSlotIds()
    {
        return sortedAdSlotIds;
    }

    public void setSortedAdSlotIds(List<Long> sortedAdSlotIds)
    {
        this.sortedAdSlotIds = sortedAdSlotIds;
    }

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("AdOrderConfigVO{");
        sb.append("sortedAdSlotIds=").append(sortedAdSlotIds != null ? sortedAdSlotIds.size() + " items" : "null");
        sb.append('}');
        return sb.toString();
    }
}
