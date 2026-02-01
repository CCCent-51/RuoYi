package com.ruoyi.system.domain.dto;

import java.util.List;

/**
 * 手动推送请求DTO
 */
public class CallbackPushRequestDTO
{
    /**
     * 快应用用户表主键ID列表，单次最多50个
     */
    private List<Long> ids;

    public List<Long> getIds()
    {
        return ids;
    }

    public void setIds(List<Long> ids)
    {
        this.ids = ids;
    }
}

