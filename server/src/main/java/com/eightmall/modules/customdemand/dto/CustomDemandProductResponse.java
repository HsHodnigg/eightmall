package com.eightmall.modules.customdemand.dto;

/**
 * 定制需求关联商品快照响应。
 */
public class CustomDemandProductResponse {

    private Long id;

    private String name;

    private String coverImage;

    private String productType;

    private String priceDisplayMode;

    private Integer displayPrice;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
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

    public Integer getDisplayPrice() {
        return displayPrice;
    }

    public void setDisplayPrice(Integer displayPrice) {
        this.displayPrice = displayPrice;
    }
}
