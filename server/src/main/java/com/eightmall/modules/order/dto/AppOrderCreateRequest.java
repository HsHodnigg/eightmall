package com.eightmall.modules.order.dto;

import jakarta.validation.constraints.NotNull;

public class AppOrderCreateRequest extends AppOrderPreviewRequest {

    @Override
    @NotNull(message = "收货地址不能为空")
    public Long getAddressId() {
        return super.getAddressId();
    }
}
