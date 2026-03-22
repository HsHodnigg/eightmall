package com.eightmall.modules.address.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.address.dto.AddressResponse;
import com.eightmall.modules.address.dto.AppAddressSaveRequest;
import com.eightmall.modules.address.entity.AddressEntity;
import com.eightmall.modules.address.mapper.AddressMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AddressService {

    private static final Logger log = LoggerFactory.getLogger(AddressService.class);

    private final AddressMapper addressMapper;

    public AddressService(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    public List<AddressResponse> list(Long userId) {
        LambdaQueryWrapper<AddressEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressEntity::getUserId, userId)
                .isNull(AddressEntity::getDeletedAt)
                .orderByDesc(AddressEntity::getIsDefault)
                .orderByDesc(AddressEntity::getUpdatedAt)
                .orderByDesc(AddressEntity::getId);
        return addressMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
    }

    public AddressResponse getDefault(Long userId) {
        LambdaQueryWrapper<AddressEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressEntity::getUserId, userId)
                .isNull(AddressEntity::getDeletedAt)
                .eq(AddressEntity::getIsDefault, true);
        AddressEntity entity = addressMapper.selectOne(wrapper);
        return entity == null ? null : toResponse(entity);
    }

    public AddressResponse getDetail(Long userId, Long id) {
        return toResponse(getExistingAddress(userId, id));
    }

    public AddressResponse create(Long userId, AppAddressSaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        AddressEntity entity = new AddressEntity();
        entity.setUserId(userId);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        fillEntity(entity, request);
        addressMapper.insert(entity);
        ensureDefaultConsistency(userId, entity.getId());
        log.info("address created, userId={}, addressId={}, receiverName={}, isDefault={}",
                userId, entity.getId(), entity.getReceiverName(), entity.getIsDefault());
        return toResponse(addressMapper.selectById(entity.getId()));
    }

    public AddressResponse update(Long userId, Long id, AppAddressSaveRequest request) {
        AddressEntity entity = getExistingAddress(userId, id);
        Boolean previousDefault = entity.getIsDefault();
        fillEntity(entity, request);
        entity.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(entity);
        ensureDefaultConsistency(userId, entity.getId());
        log.info("address updated, userId={}, addressId={}, receiverName={}, isDefault={} -> {}",
                userId, entity.getId(), entity.getReceiverName(), previousDefault, entity.getIsDefault());
        return toResponse(addressMapper.selectById(entity.getId()));
    }

    public Boolean delete(Long userId, Long id) {
        AddressEntity entity = getExistingAddress(userId, id);
        Boolean wasDefault = entity.getIsDefault();
        
        // 软删除
        entity.setDeletedAt(LocalDateTime.now());
        entity.setUpdatedAt(entity.getDeletedAt());
        addressMapper.updateById(entity);
        
        if (Boolean.TRUE.equals(wasDefault)) {
            promoteFirstAsDefault(userId);
        }
        log.info("address deleted, userId={}, addressId={}, receiverName={}, wasDefault={}",
                userId, entity.getId(), entity.getReceiverName(), wasDefault);
        return true;
    }

    private void fillEntity(AddressEntity entity, AppAddressSaveRequest request) {
        entity.setReceiverName(request.getReceiverName().trim());
        entity.setPhone(request.getPhone().trim());
        entity.setProvince(request.getProvince().trim());
        entity.setCity(request.getCity().trim());
        entity.setDistrict(request.getDistrict().trim());
        entity.setDetailAddress(request.getDetailAddress().trim());
        entity.setIsDefault(request.getIsDefault());
    }

    private void ensureDefaultConsistency(Long userId, Long currentId) {
        AddressEntity current = addressMapper.selectById(currentId);
        if (current == null || current.getDeletedAt() != null) {
            return;
        }
        
        // 统计用户地址数量
        LambdaQueryWrapper<AddressEntity> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(AddressEntity::getUserId, userId)
                .isNull(AddressEntity::getDeletedAt);
        Long addressCount = addressMapper.selectCount(countWrapper);
        
        boolean hasOnlyOne = addressCount == 1;
        if (Boolean.TRUE.equals(current.getIsDefault()) || hasOnlyOne) {
            // 将其他地址设为非默认
            LambdaUpdateWrapper<AddressEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(AddressEntity::getUserId, userId)
                    .isNull(AddressEntity::getDeletedAt)
                    .ne(AddressEntity::getId, currentId)
                    .set(AddressEntity::getIsDefault, false);
            addressMapper.update(null, updateWrapper);
            
            // 确保当前地址是默认地址
            if (!Boolean.TRUE.equals(current.getIsDefault())) {
                current.setIsDefault(true);
                addressMapper.updateById(current);
            }
            
            log.info("default address set, userId={}, addressId={}", userId, currentId);
            return;
        }
        
        // 检查是否有默认地址
        LambdaQueryWrapper<AddressEntity> defaultWrapper = new LambdaQueryWrapper<>();
        defaultWrapper.eq(AddressEntity::getUserId, userId)
                .isNull(AddressEntity::getDeletedAt)
                .eq(AddressEntity::getIsDefault, true);
        Long defaultCount = addressMapper.selectCount(defaultWrapper);
        
        if (defaultCount == 0) {
            current.setIsDefault(true);
            addressMapper.updateById(current);
            log.info("default address auto-fixed, userId={}, addressId={}", userId, currentId);
        }
    }

    private void promoteFirstAsDefault(Long userId) {
        LambdaQueryWrapper<AddressEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressEntity::getUserId, userId)
                .isNull(AddressEntity::getDeletedAt)
                .orderByDesc(AddressEntity::getUpdatedAt)
                .orderByDesc(AddressEntity::getId)
                .last("LIMIT 1");
        AddressEntity firstAddress = addressMapper.selectOne(wrapper);
        if (firstAddress != null) {
            firstAddress.setIsDefault(true);
            addressMapper.updateById(firstAddress);
            log.info("default address promoted after deletion, addressId={}", firstAddress.getId());
        }
    }

    private AddressEntity getExistingAddress(Long userId, Long id) {
        LambdaQueryWrapper<AddressEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AddressEntity::getUserId, userId)
                .eq(AddressEntity::getId, id)
                .isNull(AddressEntity::getDeletedAt);
        AddressEntity entity = addressMapper.selectOne(wrapper);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "地址不存在");
        }
        return entity;
    }

    private AddressResponse toResponse(AddressEntity entity) {
        AddressResponse response = new AddressResponse();
        response.setId(entity.getId());
        response.setReceiverName(entity.getReceiverName());
        response.setPhone(entity.getPhone());
        response.setProvince(entity.getProvince());
        response.setCity(entity.getCity());
        response.setDistrict(entity.getDistrict());
        response.setDetailAddress(entity.getDetailAddress());
        response.setFullAddress(String.join(" ", List.of(
                entity.getProvince(),
                entity.getCity(),
                entity.getDistrict(),
                entity.getDetailAddress()
        )));
        response.setIsDefault(entity.getIsDefault());
        return response;
    }
}
