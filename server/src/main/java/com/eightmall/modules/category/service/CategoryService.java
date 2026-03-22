package com.eightmall.modules.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.category.dto.AdminCategoryUpdateRequest;
import com.eightmall.modules.category.dto.CategoryResponse;
import com.eightmall.modules.category.entity.CategoryEntity;
import com.eightmall.modules.category.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public List<CategoryResponse> listForAdmin() {
        LambdaQueryWrapper<CategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNull(CategoryEntity::getDeletedAt)
                .orderByAsc(CategoryEntity::getSort)
                .orderByAsc(CategoryEntity::getId);
        return categoryMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> listEnabledForApp() {
        LambdaQueryWrapper<CategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CategoryEntity::getStatus, "enabled")
                .isNull(CategoryEntity::getDeletedAt)
                .orderByAsc(CategoryEntity::getSort)
                .orderByAsc(CategoryEntity::getId);
        return categoryMapper.selectList(wrapper).stream()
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
        categoryMapper.updateById(entity);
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
        CategoryEntity entity = categoryMapper.selectById(id);
        if (entity == null || entity.getDeletedAt() != null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "分类不存在");
        }
        return entity;
    }

    public List<CategoryResponse> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<CategoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CategoryEntity::getId, ids)
                .isNull(CategoryEntity::getDeletedAt);
        return categoryMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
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
