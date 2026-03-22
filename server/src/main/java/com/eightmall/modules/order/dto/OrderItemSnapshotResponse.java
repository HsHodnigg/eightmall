package com.eightmall.modules.order.dto;

public class OrderItemSnapshotResponse {

    private Long productId;
    private String name;
    private String subtitle;
    private String coverImage;
    private String categoryName;
    private Integer displayPrice;
    private Integer originalPrice;
    private String priceMode;
    private Boolean supportsCustom;
    private String customMode;
    private Boolean needManualConfirm;
    private String customInfoSnapshot;
    private Integer quantity;
    private Integer subtotalAmount;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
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

    public String getCustomInfoSnapshot() {
        return customInfoSnapshot;
    }

    public void setCustomInfoSnapshot(String customInfoSnapshot) {
        this.customInfoSnapshot = customInfoSnapshot;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getSubtotalAmount() {
        return subtotalAmount;
    }

    public void setSubtotalAmount(Integer subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }
}
