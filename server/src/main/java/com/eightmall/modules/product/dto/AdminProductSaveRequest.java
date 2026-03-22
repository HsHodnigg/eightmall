package com.eightmall.modules.product.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class AdminProductSaveRequest {

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 120, message = "商品名称长度不能超过 120")
    private String name;

    @Size(max = 255, message = "商品副标题长度不能超过 255")
    private String subtitle;

    @NotBlank(message = "商品主图不能为空")
    @Size(max = 255, message = "商品主图地址长度不能超过 255")
    private String coverImage;

    @NotEmpty(message = "商品轮播图至少上传一张")
    private List<@NotBlank(message = "商品图片地址不能为空") String> images = new ArrayList<>();

    @Size(max = 500, message = "商品摘要长度不能超过 500")
    private String summary;

    @Size(max = 2000, message = "商品简介长度不能超过 2000")
    private String description;

    @Size(max = 20000, message = "商品详情长度不能超过 20000")
    private String detailHtml;

    private List<@NotBlank(message = "规格信息不能为空") String> baseSpecs = new ArrayList<>();

    @NotNull(message = "商品售价不能为空")
    @Min(value = 1, message = "商品售价必须大于 0")
    private Integer displayPrice;

    @Min(value = 0, message = "划线价不能小于 0")
    private Integer originalPrice;

    @NotBlank(message = "价格模式不能为空")
    @Pattern(regexp = "fixed|quote", message = "价格模式不合法")
    private String priceMode;

    @NotBlank(message = "商品状态不能为空")
    @Pattern(regexp = "draft|published|unpublished", message = "商品状态不合法")
    private String status;

    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序不能小于 0")
    @Max(value = 9999, message = "排序不能大于 9999")
    private Integer sort;

    @NotNull(message = "请设置是否支持定制")
    private Boolean supportsCustom;

    @NotBlank(message = "定制模式不能为空")
    @Pattern(regexp = "none|optional|required", message = "定制模式不合法")
    private String customMode;

    @NotNull(message = "请设置是否需要人工确认")
    private Boolean needManualConfirm;

    @Pattern(regexp = "standard|custom", message = "商品类型不合法")
    private String productType;

    @Pattern(regexp = "fixed|starting_from|quote", message = "价格展示模式不合法")
    private String priceDisplayMode;

    private Boolean measureRequired;

    private Boolean installRequired;

    private Boolean consultationEnabled;

    private String customFormConfig;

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
}
