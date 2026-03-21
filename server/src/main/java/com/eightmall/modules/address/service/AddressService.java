package com.eightmall.modules.address.service;

import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.address.dto.AddressResponse;
import com.eightmall.modules.address.dto.AppAddressSaveRequest;
import com.eightmall.modules.address.entity.AddressEntity;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AddressService {

    private static final Logger log = LoggerFactory.getLogger(AddressService.class);

    private final Map<Long, Map<Long, AddressEntity>> addressesByUserId = new ConcurrentHashMap<>();
    private final AtomicLong addressIdGenerator = new AtomicLong(100L);

    public List<AddressResponse> list(Long userId) {
        return getUserAddresses(userId).values().stream()
                .sorted(Comparator.comparing(AddressEntity::getIsDefault).reversed()
                        .thenComparing(AddressEntity::getUpdatedAt).reversed()
                        .thenComparing(AddressEntity::getId).reversed())
                .map(this::toResponse)
                .toList();
    }

    public AddressResponse getDefault(Long userId) {
        return getUserAddresses(userId).values().stream()
                .filter(address -> Boolean.TRUE.equals(address.getIsDefault()))
                .findFirst()
                .map(this::toResponse)
                .orElse(null);
    }

    public AddressResponse getDetail(Long userId, Long id) {
        return toResponse(getExistingAddress(userId, id));
    }

    public AddressResponse create(Long userId, AppAddressSaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        AddressEntity entity = new AddressEntity();
        entity.setId(addressIdGenerator.incrementAndGet());
        entity.setUserId(userId);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        fillEntity(entity, request);
        getOrCreateUserAddresses(userId).put(entity.getId(), entity);
        ensureDefaultConsistency(userId, entity.getId());
        log.info("address created, userId={}, addressId={}, receiverName={}, isDefault={}",
                userId, entity.getId(), entity.getReceiverName(), entity.getIsDefault());
        return toResponse(entity);
    }

    public AddressResponse update(Long userId, Long id, AppAddressSaveRequest request) {
        AddressEntity entity = getExistingAddress(userId, id);
        Boolean previousDefault = entity.getIsDefault();
        fillEntity(entity, request);
        entity.setUpdatedAt(LocalDateTime.now());
        ensureDefaultConsistency(userId, entity.getId());
        log.info("address updated, userId={}, addressId={}, receiverName={}, isDefault={} -> {}",
                userId, entity.getId(), entity.getReceiverName(), previousDefault, entity.getIsDefault());
        return toResponse(entity);
    }

    public Boolean delete(Long userId, Long id) {
        Map<Long, AddressEntity> addresses = getUserAddresses(userId);
        AddressEntity removed = addresses.remove(id);
        if (removed == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "地址不存在");
        }
        if (Boolean.TRUE.equals(removed.getIsDefault())) {
            promoteFirstAsDefault(addresses);
        }
        log.info("address deleted, userId={}, addressId={}, receiverName={}, wasDefault={}",
                userId, removed.getId(), removed.getReceiverName(), removed.getIsDefault());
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
        Map<Long, AddressEntity> addresses = getUserAddresses(userId);
        AddressEntity current = addresses.get(currentId);
        if (current == null) {
            return;
        }
        boolean hasOnlyOne = addresses.size() == 1;
        if (Boolean.TRUE.equals(current.getIsDefault()) || hasOnlyOne) {
            for (AddressEntity address : addresses.values()) {
                address.setIsDefault(address.getId().equals(currentId));
            }
            log.info("default address set, userId={}, addressId={}", userId, currentId);
            return;
        }
        if (addresses.values().stream().noneMatch(address -> Boolean.TRUE.equals(address.getIsDefault()))) {
            current.setIsDefault(true);
            log.info("default address auto-fixed, userId={}, addressId={}", userId, currentId);
        }
    }

    private void promoteFirstAsDefault(Map<Long, AddressEntity> addresses) {
        addresses.values().stream()
                .sorted(Comparator.comparing(AddressEntity::getUpdatedAt).reversed()
                        .thenComparing(AddressEntity::getId).reversed())
                .findFirst()
                .ifPresent(address -> {
                    address.setIsDefault(true);
                    log.info("default address promoted after deletion, addressId={}", address.getId());
                });
    }

    private Map<Long, AddressEntity> getOrCreateUserAddresses(Long userId) {
        return addressesByUserId.computeIfAbsent(userId, key -> new ConcurrentHashMap<>());
    }

    private Map<Long, AddressEntity> getUserAddresses(Long userId) {
        return addressesByUserId.getOrDefault(userId, Map.of());
    }

    private AddressEntity getExistingAddress(Long userId, Long id) {
        AddressEntity entity = getUserAddresses(userId).get(id);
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
