package com.eightmall.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.system.dto.SystemConfigResponse;
import com.eightmall.modules.system.entity.SystemConfigEntity;
import com.eightmall.modules.system.mapper.SystemConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统配置服务。
 */
@Service
public class SystemConfigService {

    private static final Logger log = LoggerFactory.getLogger(SystemConfigService.class);

    private final SystemConfigMapper systemConfigMapper;

    public SystemConfigService(SystemConfigMapper systemConfigMapper) {
        this.systemConfigMapper = systemConfigMapper;
    }

    /**
     * 获取所有配置。
     */
    public List<SystemConfigResponse> getAllConfigs() {
        List<SystemConfigEntity> entities = systemConfigMapper.selectList(
                new LambdaQueryWrapper<SystemConfigEntity>()
                        .orderByAsc(SystemConfigEntity::getConfigKey)
        );
        return entities.stream().map(this::toResponse).toList();
    }

    /**
     * 按 key 获取配置。
     */
    public SystemConfigEntity getByKey(String key) {
        LambdaQueryWrapper<SystemConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfigEntity::getConfigKey, key);
        return systemConfigMapper.selectOne(wrapper);
    }

    /**
     * 按 key 更新配置值。
     */
    public void updateByKey(String key, String value) {
        SystemConfigEntity entity = getByKey(key);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "配置项不存在: " + key);
        }
        
        LambdaUpdateWrapper<SystemConfigEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SystemConfigEntity::getConfigKey, key)
                .set(SystemConfigEntity::getConfigValue, value)
                .set(SystemConfigEntity::getUpdatedAt, LocalDateTime.now());
        systemConfigMapper.update(null, updateWrapper);
        
        log.info("system config updated, key={}", key);
    }

    private SystemConfigResponse toResponse(SystemConfigEntity entity) {
        SystemConfigResponse response = new SystemConfigResponse();
        response.setConfigKey(entity.getConfigKey());
        response.setConfigValue(entity.getConfigValue());
        response.setDescription(entity.getDescription());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
