package com.eightmall.modules.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eightmall.modules.admin.entity.AdminUserEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员 Mapper 接口。
 */
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUserEntity> {
}
