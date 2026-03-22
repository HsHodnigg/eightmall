package com.eightmall.modules.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AppOrderPreviewRequest {

    @Pattern(regexp = "cart|buy_now", message = "订单来源不合法")
    private String source;

    private Long addressId;

    private Long productId;

    @Min(value = 1, message = "购买数量至少为 1")
    @Max(value = 99, message = "购买数量不能超过 99")
    private Integer quantity;

    @Size(max = 500, message = "订单备注长度不能超过 500")
    private String remark;

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
