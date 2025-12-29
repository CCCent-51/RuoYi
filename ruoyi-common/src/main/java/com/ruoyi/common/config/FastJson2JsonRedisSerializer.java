package com.ruoyi.common.config;

import java.nio.charset.Charset;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.filter.Filter;
import com.ruoyi.common.constant.Constants;

/**
 * Redis使用FastJson序列化（移除@type字段优化版）
 *
 * @author ruoyi
 */
public class FastJson2JsonRedisSerializer<T> implements RedisSerializer<T>
{
    public static final Charset DEFAULT_CHARSET = Charset.forName("UTF-8");

    static final Filter AUTO_TYPE_FILTER = JSONReader.autoTypeFilter(Constants.JSON_WHITELIST_STR);

    private Class<T> clazz;

    public FastJson2JsonRedisSerializer(Class<T> clazz)
    {
        super();
        this.clazz = clazz;
    }

    @Override
    public byte[] serialize(T t) throws SerializationException
    {
        if (t == null)
        {
            return new byte[0];
        }
        // 关键修改1：移除 JSONWriter.Feature.WriteClassName 特性，不再生成@type字段
        // 直接序列化对象，不写入类名信息
        return JSON.toJSONString(t).getBytes(DEFAULT_CHARSET);

        // 若你需要启用其他FastJson序列化特性，可传入特性数组（示例，无需额外添加，保持简洁即可）
        // return JSON.toJSONString(t, new JSONWriter.Feature[]{}).getBytes(DEFAULT_CHARSET);
    }

    @Override
    public T deserialize(byte[] bytes) throws SerializationException
    {
        if (bytes == null || bytes.length <= 0)
        {
            return null;
        }
        // 关键说明：保留 SupportAutoType 不影响，配合 clazz 参数可正常反序列化（无@type也能识别）
        String json = new String(bytes, DEFAULT_CHARSET);
        return JSON.parseObject(json, clazz, JSONReader.Feature.SupportAutoType);
    }
}