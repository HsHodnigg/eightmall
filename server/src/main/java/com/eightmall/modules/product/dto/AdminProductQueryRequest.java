package com.eightmall.modules.product.dto;

import com.eightmall.common.model.PageRequest;
import jakarta.validation.constraints.Pattern;

public class AdminProductQueryRequest extends PageRequest {

    private String keyword;
    private Long categoryId;

    @Pattern(regexp = "draft|published|unpublished", message = "商品状态不合法")
    private String status;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
