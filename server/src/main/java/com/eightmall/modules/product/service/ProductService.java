package com.eightmall.modules.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.common.model.PageResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.eightmall.modules.category.dto.CategoryResponse;
import com.eightmall.modules.category.entity.CategoryEntity;
import com.eightmall.modules.category.service.CategoryService;
import com.eightmall.modules.product.dto.AdminProductQueryRequest;
import com.eightmall.modules.product.dto.AdminProductSaveRequest;
import com.eightmall.modules.product.dto.AppProductQueryRequest;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.entity.ProductEntity;
import com.eightmall.modules.product.mapper.ProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final ProductMapper productMapper;
    private final CategoryService categoryService;

    public ProductService(ProductMapper productMapper, CategoryService categoryService) {
        this.productMapper = productMapper;
        this.categoryService = categoryService;
    }

    public PageResponse<ProductResponse> listForAdmin(AdminProductQueryRequest request) {
        Page<ProductEntity> page = new Page<>(request.getPage(), request.getPageSize());
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        
        // 过滤已删除
        wrapper.isNull(ProductEntity::getDeletedAt);
        
        // 按关键字搜索
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            String keyword = request.getKeyword().trim();
            wrapper.and(w -> w.like(ProductEntity::getName, keyword)
                    .or().like(ProductEntity::getSubtitle, keyword)
                    .or().like(ProductEntity::getSummary, keyword));
        }
        
        // 按分类过滤
        if (request.getCategoryId() != null) {
            wrapper.eq(ProductEntity::getCategoryId, request.getCategoryId());
        }
        
        // 按状态过滤
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            wrapper.eq(ProductEntity::getStatus, request.getStatus());
        }
        
        // 按商品类型过滤
        if (request.getProductType() != null && !request.getProductType().isBlank()) {
            wrapper.eq(ProductEntity::getProductType, request.getProductType());
        }
        
        // 排序：sort DESC, updatedAt DESC, id DESC
        wrapper.orderByDesc(ProductEntity::getSort)
                .orderByDesc(ProductEntity::getUpdatedAt)
                .orderByDesc(ProductEntity::getId);
        
        Page<ProductEntity> resultPage = productMapper.selectPage(page, wrapper);
        List<ProductResponse> items = resultPage.getRecords().stream()
                .map(this::toResponse)
                .toList();
        
        return PageResponse.of(items, resultPage.getTotal(), request.getPage(), request.getPageSize());
    }

    public PageResponse<ProductResponse> listForApp(AppProductQueryRequest request) {
        Page<ProductEntity> page = new Page<>(request.getPage(), request.getPageSize());
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已发布且未删除的商品
        wrapper.eq(ProductEntity::getStatus, "published")
                .isNull(ProductEntity::getDeletedAt);
        
        // 按关键字搜索
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            String keyword = request.getKeyword().trim();
            wrapper.and(w -> w.like(ProductEntity::getName, keyword)
                    .or().like(ProductEntity::getSubtitle, keyword)
                    .or().like(ProductEntity::getSummary, keyword));
        }
        
        // 按分类过滤
        if (request.getCategoryId() != null) {
            wrapper.eq(ProductEntity::getCategoryId, request.getCategoryId());
        }
        
        // 排序
        wrapper.orderByDesc(ProductEntity::getSort)
                .orderByDesc(ProductEntity::getUpdatedAt)
                .orderByDesc(ProductEntity::getId);
        
        Page<ProductEntity> resultPage = productMapper.selectPage(page, wrapper);
        List<ProductResponse> items = resultPage.getRecords().stream()
                .map(this::toResponse)
                .toList();
        
        return PageResponse.of(items, resultPage.getTotal(), request.getPage(), request.getPageSize());
    }

    public ProductResponse getForAdmin(Long id) {
        return toResponse(getById(id));
    }

    public ProductResponse getPublishedForApp(Long id) {
        ProductEntity entity = getById(id);
        if (!"published".equals(entity.getStatus())) {
            throw new BusinessException(ApiCode.NOT_FOUND, "商品不存在");
        }
        return toResponse(entity);
    }

    public ProductResponse create(AdminProductSaveRequest request) {
        validateRequest(request);
        LocalDateTime now = LocalDateTime.now();
        ProductEntity entity = new ProductEntity();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        fillEntity(entity, request);
        productMapper.insert(entity);
        log.info("product created, productId={}, categoryId={}, name={}, status={}, priceMode={}, displayPrice={}",
                entity.getId(), entity.getCategoryId(), entity.getName(), entity.getStatus(), entity.getPriceMode(), entity.getDisplayPrice());
        return toResponse(entity);
    }

    public ProductResponse update(Long id, AdminProductSaveRequest request) {
        validateRequest(request);
        ProductEntity entity = getById(id);
        String previousStatus = entity.getStatus();
        Integer previousPrice = entity.getDisplayPrice();
        fillEntity(entity, request);
        entity.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(entity);
        log.info("product updated, productId={}, categoryId={}, name={}, status={} -> {}, displayPrice={} -> {}",
                entity.getId(), entity.getCategoryId(), entity.getName(),
                previousStatus, entity.getStatus(), previousPrice, entity.getDisplayPrice());
        return toResponse(entity);
    }

    public ProductResponse publish(Long id) {
        ProductEntity entity = getById(id);
        String previousStatus = entity.getStatus();
        entity.setStatus("published");
        entity.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(entity);
        log.info("product published, productId={}, name={}, status={} -> {}",
                entity.getId(), entity.getName(), previousStatus, entity.getStatus());
        return toResponse(entity);
    }

    public ProductResponse unpublish(Long id) {
        ProductEntity entity = getById(id);
        String previousStatus = entity.getStatus();
        entity.setStatus("unpublished");
        entity.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(entity);
        log.info("product unpublished, productId={}, name={}, status={} -> {}",
                entity.getId(), entity.getName(), previousStatus, entity.getStatus());
        return toResponse(entity);
    }

    public Boolean delete(Long id) {
        ProductEntity entity = getById(id);
        entity.setDeletedAt(LocalDateTime.now());
        entity.setUpdatedAt(entity.getDeletedAt());
        productMapper.updateById(entity);
        log.info("product deleted, productId={}, categoryId={}, name={}", entity.getId(), entity.getCategoryId(), entity.getName());
        return true;
    }

    private void validateRequest(AdminProductSaveRequest request) {
        CategoryEntity category = categoryService.requireEnabledCategory(request.getCategoryId());
        if (request.getOriginalPrice() != null && request.getOriginalPrice() > 0
                && request.getOriginalPrice() < request.getDisplayPrice()) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "划线价不能小于售价");
        }
        if ("quote".equals(request.getPriceMode()) && Boolean.FALSE.equals(request.getNeedManualConfirm())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "报价商品必须开启人工确认");
        }
        if ("none".equals(request.getCustomMode()) && Boolean.TRUE.equals(request.getSupportsCustom())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "支持定制的商品不能使用 none 定制模式");
        }
        if (!"none".equals(request.getCustomMode()) && Boolean.FALSE.equals(request.getSupportsCustom())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "未开启定制时，定制模式必须为 none");
        }
        if (!"enabled".equals(category.getStatus())) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "所选分类不可用");
        }
        
        // T19: 商品类型和价格展示模式校验
        String productType = request.getProductType() != null ? request.getProductType() : "standard";
        String priceDisplayMode = request.getPriceDisplayMode() != null ? request.getPriceDisplayMode() : "fixed";
        
        if ("standard".equals(productType) && !"fixed".equals(priceDisplayMode)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "标准商品的价格展示模式必须为 fixed");
        }
        if ("custom".equals(productType) && "fixed".equals(priceDisplayMode)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "定制商品的价格展示模式不能为 fixed，应为 starting_from 或 quote");
        }
        if ("custom".equals(productType)) {
            validateJsonConfig(request.getCustomFormConfig(), "定制表单配置必须是合法 JSON");
        }
    }

    private void fillEntity(ProductEntity entity, AdminProductSaveRequest request) {
        String productType = request.getProductType() != null ? request.getProductType() : "standard";
        entity.setCategoryId(request.getCategoryId());
        entity.setName(request.getName().trim());
        entity.setSubtitle(trimToNull(request.getSubtitle()));
        entity.setCoverImage(request.getCoverImage().trim());
        entity.setImages(cleanList(request.getImages()));
        entity.setSummary(trimToNull(request.getSummary()));
        entity.setDescription(trimToNull(request.getDescription()));
        entity.setDetailHtml(trimToNull(request.getDetailHtml()));
        entity.setBaseSpecs(cleanList(request.getBaseSpecs()));
        entity.setDisplayPrice(request.getDisplayPrice());
        entity.setOriginalPrice(request.getOriginalPrice());
        entity.setPriceMode(request.getPriceMode());
        entity.setStatus(request.getStatus());
        entity.setSort(request.getSort());
        entity.setSupportsCustom(request.getSupportsCustom());
        entity.setCustomMode(request.getCustomMode());
        entity.setNeedManualConfirm(request.getNeedManualConfirm());
        
        // T19: 商品双模式字段
        entity.setProductType(productType);
        entity.setPriceDisplayMode(request.getPriceDisplayMode() != null ? request.getPriceDisplayMode() : "fixed");
        entity.setMeasureRequired("custom".equals(productType) && request.getMeasureRequired() != null ? request.getMeasureRequired() : false);
        entity.setInstallRequired("custom".equals(productType) && request.getInstallRequired() != null ? request.getInstallRequired() : false);
        entity.setConsultationEnabled("custom".equals(productType) && request.getConsultationEnabled() != null ? request.getConsultationEnabled() : false);
        entity.setCustomFormConfig("custom".equals(productType) ? trimToNull(request.getCustomFormConfig()) : null);
    }

    private ProductResponse toResponse(ProductEntity entity) {
        ProductResponse response = new ProductResponse();
        response.setId(entity.getId());
        response.setCategoryId(entity.getCategoryId());
        CategoryResponse category = categoryService.listByIds(List.of(entity.getCategoryId())).stream().findFirst().orElse(null);
        response.setCategory(category);
        response.setName(entity.getName());
        response.setSubtitle(entity.getSubtitle());
        response.setCoverImage(entity.getCoverImage());
        response.setImages(entity.getImages() != null ? new ArrayList<>(entity.getImages()) : new ArrayList<>());
        response.setSummary(entity.getSummary());
        response.setDescription(entity.getDescription());
        response.setDetailHtml(entity.getDetailHtml());
        response.setBaseSpecs(entity.getBaseSpecs() != null ? new ArrayList<>(entity.getBaseSpecs()) : new ArrayList<>());
        response.setDisplayPrice(entity.getDisplayPrice());
        response.setOriginalPrice(entity.getOriginalPrice());
        response.setPriceMode(entity.getPriceMode());
        response.setStatus(entity.getStatus());
        response.setSort(entity.getSort());
        response.setSupportsCustom(entity.getSupportsCustom());
        response.setCustomMode(entity.getCustomMode());
        response.setNeedManualConfirm(entity.getNeedManualConfirm());
        
        // T19: 商品双模式字段
        String productType = entity.getProductType() != null ? entity.getProductType() : "standard";
        response.setProductType(productType);
        response.setPriceDisplayMode(entity.getPriceDisplayMode() != null ? entity.getPriceDisplayMode() : "fixed");
        response.setMeasureRequired(entity.getMeasureRequired() != null ? entity.getMeasureRequired() : false);
        response.setInstallRequired(entity.getInstallRequired() != null ? entity.getInstallRequired() : false);
        response.setConsultationEnabled(entity.getConsultationEnabled() != null ? entity.getConsultationEnabled() : false);
        response.setCustomFormConfig(entity.getCustomFormConfig());
        
        // T19: 设置 allowedActions
        if ("standard".equals(productType)) {
            response.setAllowedActions(Arrays.asList("add_to_cart", "buy_now"));
        } else {
            boolean consultationEnabled = entity.getConsultationEnabled() != null && entity.getConsultationEnabled();
            if (consultationEnabled) {
                response.setAllowedActions(Arrays.asList("get_quote", "contact_merchant", "book_measure"));
            } else {
                response.setAllowedActions(Arrays.asList("get_quote", "book_measure"));
            }
        }
        
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    private ProductEntity getById(Long id) {
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null || entity.getDeletedAt() != null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "商品不存在");
        }
        return entity;
    }

    private List<String> cleanList(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void validateJsonConfig(String value, String errorMessage) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return;
        }
        try {
            OBJECT_MAPPER.readTree(trimmed);
        } catch (Exception exception) {
            throw new BusinessException(ApiCode.BAD_REQUEST, errorMessage);
        }
    }
}
