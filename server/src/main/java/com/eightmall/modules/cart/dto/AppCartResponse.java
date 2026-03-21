package com.eightmall.modules.cart.dto;

import java.util.ArrayList;
import java.util.List;

public class AppCartResponse {

    private List<CartItemResponse> items = new ArrayList<>();
    private Integer totalQuantity;
    private Integer selectedQuantity;
    private Integer selectedItemCount;
    private Integer selectedAmount;
    private Integer selectedQuoteItemCount;

    public List<CartItemResponse> getItems() {
        return items;
    }

    public void setItems(List<CartItemResponse> items) {
        this.items = items;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Integer getSelectedQuantity() {
        return selectedQuantity;
    }

    public void setSelectedQuantity(Integer selectedQuantity) {
        this.selectedQuantity = selectedQuantity;
    }

    public Integer getSelectedItemCount() {
        return selectedItemCount;
    }

    public void setSelectedItemCount(Integer selectedItemCount) {
        this.selectedItemCount = selectedItemCount;
    }

    public Integer getSelectedAmount() {
        return selectedAmount;
    }

    public void setSelectedAmount(Integer selectedAmount) {
        this.selectedAmount = selectedAmount;
    }

    public Integer getSelectedQuoteItemCount() {
        return selectedQuoteItemCount;
    }

    public void setSelectedQuoteItemCount(Integer selectedQuoteItemCount) {
        this.selectedQuoteItemCount = selectedQuoteItemCount;
    }
}
