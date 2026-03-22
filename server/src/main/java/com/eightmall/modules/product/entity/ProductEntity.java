package com.eightmall.modules.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eightmall.common.typehandler.JsonListStringTypeHandler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品实体。
 */
@TableName(value = "products", autoResultMap = true)
public class ProductEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;

    private String name;

    private String subtitle;

    private String coverImage;

    @TableField(typeHandler = JsonListStringTypeHandler.class)
    private List<String> images = new ArrayList<>();

    private String summary;

    private String description;

    private String detailHtml;

    @TableField(typeHandler = JsonListStringTypeHandler.class)
    private List<String> baseSpecs = new ArrayList<>();

    private Integer displayPrice;

    private Integer originalPrice;

    private String priceMode;

    private String status;

    private String productType;

    private String priceDisplayMode;

    private Boolean measureRequired;

    private Boolean installRequired;

    private Boolean consultationEnabled;

    private String customFormConfig;

    private Integer sort;

    private Integer stock;

    private Boolean supportsCustom;

    private String customMode;

    private String customConfig;

    private Boolean needManualConfirm;

    @TableField(typeHandler = JsonListStringTypeHandler.class)
    private List<String> purchaseNotes = new ArrayList<>();

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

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

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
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

    public String getCustomConfig() {
        return customConfig;
    }

    public void setCustomConfig(String customConfig) {
        this.customConfig = customConfig;
    }

    public List<String> getPurchaseNotes() {
        return purchaseNotes;
    }

    public void setPurchaseNotes(List<String> purchaseNotes) {
        this.purchaseNotes = purchaseNotes;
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

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
