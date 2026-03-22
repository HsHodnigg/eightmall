package com.eightmall.modules.product.dto;

import com.eightmall.modules.category.dto.CategoryResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProductResponse {

    private Long id;
    private Long categoryId;
    private CategoryResponse category;
    private String name;
    private String subtitle;
    private String coverImage;
    private List<String> images = new ArrayList<>();
    private String summary;
    private String description;
    private String detailHtml;
    private List<String> baseSpecs = new ArrayList<>();
    private Integer displayPrice;
    private Integer originalPrice;
    private String priceMode;
    private String status;
    private Integer sort;
    private Boolean supportsCustom;
    private String customMode;
    private Boolean needManualConfirm;
    private String productType;
    private String priceDisplayMode;
    private Boolean measureRequired;
    private Boolean installRequired;
    private Boolean consultationEnabled;
    private String customFormConfig;
    private List<String> allowedActions = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public CategoryResponse getCategory() {
        return category;
    }

    public void setCategory(CategoryResponse category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDetailHtml() {
        return detailHtml;
    }

    public void setDetailHtml(String detailHtml) {
        this.detailHtml = detailHtml;
    }

    public List<String> getBaseSpecs() {
        return baseSpecs;
    }

    public void setBaseSpecs(List<String> baseSpecs) {
        this.baseSpecs = baseSpecs;
    }

    public Integer getDisplayPrice() {
        return displayPrice;
    }

    public void setDisplayPrice(Integer displayPrice) {
        this.displayPrice = displayPrice;
    }

    public Integer getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(Integer originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getPriceMode() {
        return priceMode;
    }

    public void setPriceMode(String priceMode) {
        this.priceMode = priceMode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getSupportsCustom() {
        return supportsCustom;
    }

    public void setSupportsCustom(Boolean supportsCustom) {
        this.supportsCustom = supportsCustom;
    }

    public String getCustomMode() {
        return customMode;
    }

    public void setCustomMode(String customMode) {
        this.customMode = customMode;
    }

    public Boolean getNeedManualConfirm() {
        return needManualConfirm;
    }

    public void setNeedManualConfirm(Boolean needManualConfirm) {
        this.needManualConfirm = needManualConfirm;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getPriceDisplayMode() {
        return priceDisplayMode;
    }

    public void setPriceDisplayMode(String priceDisplayMode) {
        this.priceDisplayMode = priceDisplayMode;
    }

    public Boolean getMeasureRequired() {
        return measureRequired;
    }

    public void setMeasureRequired(Boolean measureRequired) {
        this.measureRequired = measureRequired;
    }

    public Boolean getInstallRequired() {
        return installRequired;
    }

    public void setInstallRequired(Boolean installRequired) {
        this.installRequired = installRequired;
    }

    public Boolean getConsultationEnabled() {
        return consultationEnabled;
    }

    public void setConsultationEnabled(Boolean consultationEnabled) {
        this.consultationEnabled = consultationEnabled;
    }

    public String getCustomFormConfig() {
        return customFormConfig;
    }

    public void setCustomFormConfig(String customFormConfig) {
        this.customFormConfig = customFormConfig;
    }

    public List<String> getAllowedActions() {
        return allowedActions;
    }

    public void setAllowedActions(List<String> allowedActions) {
        this.allowedActions = allowedActions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
