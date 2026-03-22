package com.eightmall.modules.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eightmall.modules.product.entity.ProductEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品 Mapper 接口。
 */
@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {
}
