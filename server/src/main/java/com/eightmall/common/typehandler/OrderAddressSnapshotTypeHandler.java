package com.eightmall.common.typehandler;

import com.eightmall.modules.order.dto.OrderAddressSnapshotResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 处理 OrderAddressSnapshotResponse 与 JSON 字符串之间的转换。
 */
@MappedTypes(OrderAddressSnapshotResponse.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class OrderAddressSnapshotTypeHandler extends BaseTypeHandler<OrderAddressSnapshotResponse> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, OrderAddressSnapshotResponse parameter, JdbcType jdbcType) throws SQLException {
        try {
            ps.setString(i, OBJECT_MAPPER.writeValueAsString(parameter));
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to serialize OrderAddressSnapshotResponse to JSON", e);
        }
    }

    @Override
    public OrderAddressSnapshotResponse getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parseJson(rs.getString(columnName));
    }

    @Override
    public OrderAddressSnapshotResponse getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parseJson(rs.getString(columnIndex));
    }

    @Override
    public OrderAddressSnapshotResponse getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parseJson(cs.getString(columnIndex));
    }

    private OrderAddressSnapshotResponse parseJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, OrderAddressSnapshotResponse.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
