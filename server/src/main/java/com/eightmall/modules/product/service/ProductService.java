package com.eightmall.modules.product.service;

import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.category.dto.CategoryResponse;
import com.eightmall.modules.category.entity.CategoryEntity;
import com.eightmall.modules.category.service.CategoryService;
import com.eightmall.modules.product.dto.AdminProductQueryRequest;
import com.eightmall.modules.product.dto.AdminProductSaveRequest;
import com.eightmall.modules.product.dto.AppProductQueryRequest;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.entity.ProductEntity;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final Map<Long, ProductEntity> products = new ConcurrentHashMap<>();
    private final AtomicLong productIdGenerator = new AtomicLong(1000L);
    private final CategoryService categoryService;

    public ProductService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostConstruct
    public void init() {
        create(buildDemoProduct(
                1L,
                "北欧餐边柜",
                "适合客餐厅一体空间",
                "/uploads/demo-cabinet-cover.png",
                "大容量分区收纳，颜值与实用兼顾。",
                299900,
                329900,
                30
        ));
        create(buildDemoProduct(
                2L,
                "落地展示架",
                "轻量层板结构，适合玄关和客厅",
                "/uploads/demo-shelf-cover.png",
                "高频取放更顺手，兼顾陈列与收纳。",
                159900,
                199900,
                20
        ));
        create(buildDemoProduct(
                3L,
                "玄关定制收纳组合",
                "支持按户型定制尺寸与布局",
                "/uploads/demo-custom-cover.png",
                "适合异形空间，按需求组合开放格与封闭柜。",
                0,
                null,
                10
        ));
    }

    public PageResponse<ProductResponse> listForAdmin(AdminProductQueryRequest request) {
        List<ProductResponse> all = products.values()
                .stream()
                .filter(product -> matchesKeyword(product, request.getKeyword()))
                .filter(product -> request.getCategoryId() == null || Objects.equals(product.getCategoryId(), request.getCategoryId()))
                .filter(product -> request.getStatus() == null || request.getStatus().isBlank()
                        || request.getStatus().equals(product.getStatus()))
                .sorted(Comparator.comparing(ProductEntity::getSort).reversed()
                        .thenComparing(ProductEntity::getUpdatedAt).reversed()
                        .thenComparing(ProductEntity::getId).reversed())
                .map(this::toResponse)
                .toList();
        return paginate(all, request.getPage(), request.getPageSize());
    }

    public PageResponse<ProductResponse> listForApp(AppProductQueryRequest request) {
        List<ProductResponse> all = products.values()
                .stream()
                .filter(product -> "published".equals(product.getStatus()))
                .filter(product -> matchesKeyword(product, request.getKeyword()))
                .filter(product -> request.getCategoryId() == null || Objects.equals(product.getCategoryId(), request.getCategoryId()))
                .sorted(Comparator.comparing(ProductEntity::getSort).reversed()
                        .thenComparing(ProductEntity::getUpdatedAt).reversed()
                        .thenComparing(ProductEntity::getId).reversed())
                .map(this::toResponse)
                .toList();
        return paginate(all, request.getPage(), request.getPageSize());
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
        entity.setId(productIdGenerator.incrementAndGet());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        fillEntity(entity, request);
        products.put(entity.getId(), entity);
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
        log.info("product published, productId={}, name={}, status={} -> {}",
                entity.getId(), entity.getName(), previousStatus, entity.getStatus());
        return toResponse(entity);
    }

    public ProductResponse unpublish(Long id) {
        ProductEntity entity = getById(id);
        String previousStatus = entity.getStatus();
        entity.setStatus("unpublished");
        entity.setUpdatedAt(LocalDateTime.now());
        log.info("product unpublished, productId={}, name={}, status={} -> {}",
                entity.getId(), entity.getName(), previousStatus, entity.getStatus());
        return toResponse(entity);
    }

    public Boolean delete(Long id) {
        ProductEntity removed = products.remove(id);
        if (removed == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "商品不存在");
        }
        log.info("product deleted, productId={}, categoryId={}, name={}", removed.getId(), removed.getCategoryId(), removed.getName());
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
    }

    private AdminProductSaveRequest buildDemoProduct(
            Long categoryId,
            String name,
            String subtitle,
            String coverImage,
            String summary,
            Integer displayPrice,
            Integer originalPrice,
            Integer sort
    ) {
        AdminProductSaveRequest request = new AdminProductSaveRequest();
        request.setCategoryId(categoryId);
        request.setName(name);
        request.setSubtitle(subtitle);
        request.setCoverImage(coverImage);
        request.setImages(List.of(coverImage));
        request.setSummary(summary);
        request.setDescription("演示商品，用于打通后台商品管理与小程序浏览体验。");
        request.setDetailHtml("<p>演示商品详情，可在后台继续编辑。</p>");
        request.setBaseSpecs(List.of("材质：演示配置", "备注：可继续补充"));
        request.setDisplayPrice(displayPrice);
        request.setOriginalPrice(originalPrice);
        request.setPriceMode(displayPrice != null && displayPrice > 0 ? "fixed" : "quote");
        request.setStatus("published");
        request.setSort(sort);
        request.setSupportsCustom(Objects.equals(categoryId, 3L));
        request.setCustomMode(Objects.equals(categoryId, 3L) ? "manual" : "none");
        request.setNeedManualConfirm(Objects.equals(categoryId, 3L));
        return request;
    }

    private void fillEntity(ProductEntity entity, AdminProductSaveRequest request) {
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
        response.setImages(new ArrayList<>(entity.getImages()));
        response.setSummary(entity.getSummary());
        response.setDescription(entity.getDescription());
        response.setDetailHtml(entity.getDetailHtml());
        response.setBaseSpecs(new ArrayList<>(entity.getBaseSpecs()));
        response.setDisplayPrice(entity.getDisplayPrice());
        response.setOriginalPrice(entity.getOriginalPrice());
        response.setPriceMode(entity.getPriceMode());
        response.setStatus(entity.getStatus());
        response.setSort(entity.getSort());
        response.setSupportsCustom(entity.getSupportsCustom());
        response.setCustomMode(entity.getCustomMode());
        response.setNeedManualConfirm(entity.getNeedManualConfirm());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    private ProductEntity getById(Long id) {
        ProductEntity entity = products.get(id);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "商品不存在");
        }
        return entity;
    }

    private boolean matchesKeyword(ProductEntity product, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String normalized = keyword.trim().toLowerCase();
        return product.getName().toLowerCase().contains(normalized)
                || (product.getSubtitle() != null && product.getSubtitle().toLowerCase().contains(normalized))
                || (product.getSummary() != null && product.getSummary().toLowerCase().contains(normalized));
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

    private PageResponse<ProductResponse> paginate(List<ProductResponse> items, int page, int pageSize) {
        int fromIndex = Math.max((page - 1) * pageSize, 0);
        if (fromIndex >= items.size()) {
            return PageResponse.of(List.of(), items.size(), page, pageSize);
        }
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        return PageResponse.of(items.subList(fromIndex, toIndex), items.size(), page, pageSize);
    }
}
