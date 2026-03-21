package com.eightmall.modules.product.dto;

import com.eightmall.common.model.PageRequest;

public class AppProductQueryRequest extends PageRequest {

    private Long categoryId;
    private String keyword;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
