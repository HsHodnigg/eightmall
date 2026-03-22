package com.eightmall.modules.address.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eightmall.modules.address.entity.AddressEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 地址 Mapper 接口。
 */
@Mapper
public interface AddressMapper extends BaseMapper<AddressEntity> {
}
