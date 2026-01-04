package com.ruoyi.common.config.serializer;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * JSON字段转Map<String, String>的类型处理器（修复类型混合问题，统一值为String类型）
 */
@MappedTypes({Map.class}) // 映射Java类型为Map
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.LONGVARCHAR}) // 映射JDBC类型为JSON/VARCHAR
public class JsonMapTypeHandler extends BaseTypeHandler<Map<String, String>> {

    // 设置参数（插入/更新时用：将Map<String, String>转为JSON字符串）
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Map<String, String> parameter, JdbcType jdbcType) throws SQLException {
        // 空Map判断，避免序列化出"{}"以外的异常格式
        if (parameter == null || parameter.isEmpty()) {
            ps.setString(i, "{}");
            return;
        }
        ps.setString(i, JSON.toJSONString(parameter));
    }

    // 从ResultSet按列名获取结果（核心：统一值为String类型）
    @Override
    public Map<String, String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String jsonStr = rs.getString(columnName);
        return parseJsonToStrMap(jsonStr);
    }

    // 从ResultSet按列索引获取结果
    @Override
    public Map<String, String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String jsonStr = rs.getString(columnIndex);
        return parseJsonToStrMap(jsonStr);
    }

    // 从CallableStatement获取结果
    @Override
    public Map<String, String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String jsonStr = cs.getString(columnIndex);
        return parseJsonToStrMap(jsonStr);
    }

    /**
     * 核心工具方法：将JSON字符串解析为 Map<String, String>，所有值统一转为String类型
     * @param jsonStr JSON字符串
     * @return Map<String, String> 键值对均为字符串类型
     */
    private Map<String, String> parseJsonToStrMap(String jsonStr) {
        // 1. JSON字符串为空，返回空Map（避免null指针）
        if (jsonStr == null || jsonStr.trim().isEmpty() || "null".equalsIgnoreCase(jsonStr.trim())) {
            return new HashMap<>();
        }

        // 2. 解析JSON为JSONObject（方便遍历键值对）
        JSONObject jsonObject = JSON.parseObject(jsonStr);
        Map<String, String> resultMap = new HashMap<>(jsonObject.size());

        // 3. 遍历所有键值对，统一将值转为String类型
        Set<String> keySet = jsonObject.keySet();
        for (String key : keySet) {
            Object valueObj = jsonObject.get(key);
            String valueStr = null;

            // 4. 按值类型进行安全转换，避免空指针
            if (valueObj == null) {
                valueStr = ""; // null值转为空字符串（可按需调整为null）
            } else if (valueObj instanceof Boolean) {
                // 布尔类型：true → "true"，false → "false"
                valueStr = ((Boolean) valueObj).toString();
            } else if (valueObj instanceof Number) {
                // 数字类型（Integer/Long/Double等）：直接转为字符串
                valueStr = valueObj.toString();
            } else if (valueObj instanceof String) {
                // 字符串类型：直接赋值，去除首尾空格
                valueStr = ((String) valueObj).trim();
            } else {
                // 其他类型（如数组、对象等）：转为JSON字符串（按需调整）
                valueStr = JSON.toJSONString(valueObj);
            }

            // 5. 存入结果Map
            resultMap.put(key, valueStr);
        }

        return resultMap;
    }
}