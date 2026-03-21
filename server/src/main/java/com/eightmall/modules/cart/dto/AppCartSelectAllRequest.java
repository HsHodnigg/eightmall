package com.eightmall.modules.cart.dto;

import jakarta.validation.constraints.NotNull;

public class AppCartSelectAllRequest {

    @NotNull(message = "selected 不能为空")
    private Boolean selected;

    public Boolean getSelected() {
        return selected;
    }

    public void setSelected(Boolean selected) {
        this.selected = selected;
    }
}
