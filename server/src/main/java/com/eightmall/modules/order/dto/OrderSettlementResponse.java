package com.eightmall.modules.order.dto;

import java.util.ArrayList;
import java.util.List;

public class OrderSettlementResponse {

    private String source;
    private String remark;
    private List<OrderItemSnapshotResponse> items = new ArrayList<>();
    private Integer itemCount;
    private Integer totalQuantity;
    private Integer totalAmount;
    private Integer freightAmount;
    private Integer payAmount;
    private Integer finalAmount;
    private OrderAddressSnapshotResponse address;

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<OrderItemSnapshotResponse> getItems() {
        return items;
    }

    public void setItems(List<OrderItemSnapshotResponse> items) {
        this.items = items;
    }

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getFreightAmount() {
        return freightAmount;
    }

    public void setFreightAmount(Integer freightAmount) {
        this.freightAmount = freightAmount;
    }

    public Integer getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(Integer payAmount) {
        this.payAmount = payAmount;
    }

    public Integer getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(Integer finalAmount) {
        this.finalAmount = finalAmount;
    }

    public OrderAddressSnapshotResponse getAddress() {
        return address;
    }

    public void setAddress(OrderAddressSnapshotResponse address) {
        this.address = address;
    }
}
