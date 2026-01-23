package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 回传接口响应实体
 *
 * 用于接收广告主回传接口的统一响应：{ code, message, data }
 *
 * @author ruoyi
 * @date 2026-01-23
 */
public class CallbackResponse
{
    /** 返回码：0-成功，其他-失败 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 响应数据，可能为对象或数组 */
    private Object data;

    public Integer getCode()
    {
        return code;
    }

    public void setCode(Integer code)
    {
        this.code = code;
    }

    public String getMessage()
    {
        return message;
    }

    public void setMessage(String message)
    {
        this.message = message;
    }

    public Object getData()
    {
        return data;
    }

    public void setData(Object data)
    {
        this.data = data;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
            .append("code", code)
            .append("message", message)
            .append("data", data)
            .toString();
    }
}


