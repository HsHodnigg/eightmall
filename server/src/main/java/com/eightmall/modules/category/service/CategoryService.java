package com.eightmall.modules.category.service;

import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.category.dto.AdminCategoryUpdateRequest;
import com.eightmall.modules.category.dto.CategoryResponse;
import com.eightmall.modules.category.entity.CategoryEntity;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final Map<Long, CategoryEntity> categories = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        saveFixedCategory(1L, "柜类", "cabinet", 10);
        saveFixedCategory(2L, "架类", "shelf", 20);
        saveFixedCategory(3L, "定制收纳类", "custom-storage", 30);
    }

    public List<CategoryResponse> listForAdmin() {
        return categories.values()
                .stream()
                .sorted(Comparator.comparing(CategoryEntity::getSort).thenComparing(CategoryEntity::getId))
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> listEnabledForApp() {
        return categories.values()
                .stream()
                .filter(category -> "enabled".equals(category.getStatus()))
                .sorted(Comparator.comparing(CategoryEntity::getSort).thenComparing(CategoryEntity::getId))
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse update(Long id, AdminCategoryUpdateRequest request) {
        CategoryEntity entity = getById(id);
        String previousName = entity.getName();
        String previousStatus = entity.getStatus();
        Integer previousSort = entity.getSort();
        entity.setName(request.getName().trim());
        entity.setSort(request.getSort());
        entity.setStatus(request.getStatus());
        entity.setUpdatedAt(LocalDateTime.now());
        log.info("category updated, categoryId={}, name={} -> {}, status={} -> {}, sort={} -> {}",
                entity.getId(), previousName, entity.getName(), previousStatus, entity.getStatus(), previousSort, entity.getSort());
        return toResponse(entity);
    }

    public CategoryEntity requireEnabledCategory(Long id) {
        CategoryEntity entity = getById(id);
        if (!"enabled".equals(entity.getStatus())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "所选分类不可用");
        }
        return entity;
    }

    public CategoryEntity getById(Long id) {
        CategoryEntity entity = categories.get(id);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "分类不存在");
        }
        return entity;
    }

    public List<CategoryResponse> listByIds(List<Long> ids) {
        List<CategoryResponse> result = new ArrayList<>();
        for (Long id : ids) {
            if (categories.containsKey(id)) {
                result.add(toResponse(categories.get(id)));
            }
        }
        return result;
    }

    private void saveFixedCategory(Long id, String name, String code, int sort) {
        LocalDateTime now = LocalDateTime.now();
        CategoryEntity entity = new CategoryEntity();
        entity.setId(id);
        entity.setName(name);
        entity.setCode(code);
        entity.setSort(sort);
        entity.setStatus("enabled");
        entity.setFixed(true);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        categories.put(id, entity);
        log.info("initialized fixed category, categoryId={}, code={}, name={}", entity.getId(), entity.getCode(), entity.getName());
    }

    private CategoryResponse toResponse(CategoryEntity entity) {
        CategoryResponse response = new CategoryResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setCode(entity.getCode());
        response.setSort(entity.getSort());
        response.setStatus(entity.getStatus());
        response.setFixed(entity.getFixed());
        return response;
    }
}
