package com.ruoyi.common.config.serializer;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import com.alibaba.fastjson2.JSON;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * JSON字段转Map的类型处理器（必须配置生效）
 */
@MappedTypes({Map.class}) // 映射Java类型为Map
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.LONGVARCHAR}) // 映射JDBC类型为JSON/ VARCHAR
public class JsonMapTypeHandler extends BaseTypeHandler<Map<String, String>> {

    // 设置参数（插入/更新时用）
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Map<String, String> parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, JSON.toJSONString(parameter));
    }

    // 从ResultSet按列名获取结果
    @Override
    public Map<String, String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String jsonStr = rs.getString(columnName);
        return jsonStr == null ? null : JSON.parseObject(jsonStr, Map.class);
    }

    // 从ResultSet按列索引获取结果
    @Override
    public Map<String, String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String jsonStr = rs.getString(columnIndex);
        return jsonStr == null ? null : JSON.parseObject(jsonStr, Map.class);
    }

    // 从CallableStatement获取结果
    @Override
    public Map<String, String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String jsonStr = cs.getString(columnIndex);
        return jsonStr == null ? null : JSON.parseObject(jsonStr, Map.class);
    }
}