package com.eightmall.modules.cart.dto;

import jakarta.validation.constraints.Min;

public class AppCartUpdateRequest {

    @Min(value = 1, message = "quantity 最小为 1")
    private Integer quantity;

    private Boolean selected;

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Boolean getSelected() {
        return selected;
    }

    public void setSelected(Boolean selected) {
        this.selected = selected;
    }
}
