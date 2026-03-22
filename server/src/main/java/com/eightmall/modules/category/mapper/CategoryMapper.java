package com.eightmall.modules.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eightmall.modules.category.entity.CategoryEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类 Mapper 接口。
 */
@Mapper
public interface CategoryMapper extends BaseMapper<CategoryEntity> {
}
