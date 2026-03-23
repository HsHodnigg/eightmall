package com.eightmall.modules.customdemand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eightmall.modules.customdemand.entity.CustomDemandEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定制需求单 Mapper 接口。
 */
@Mapper
public interface CustomDemandMapper extends BaseMapper<CustomDemandEntity> {
}
