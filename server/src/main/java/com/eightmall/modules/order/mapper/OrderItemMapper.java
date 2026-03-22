package com.eightmall.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eightmall.modules.order.entity.OrderItemEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单明细 Mapper 接口。
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemEntity> {
}
