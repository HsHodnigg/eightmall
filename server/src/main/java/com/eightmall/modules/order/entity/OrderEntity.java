package com.eightmall.modules.order.entity;

import com.eightmall.modules.order.dto.OrderAddressSnapshotResponse;
import com.eightmall.modules.order.dto.OrderItemSnapshotResponse;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderEntity {

    private Long id;
    private Long userId;
    private String orderNo;
    private String status;
    private String source;
    private String remark;
    private Integer itemCount;
    private Integer totalQuantity;
    private Integer totalAmount;
    private Integer freightAmount;
    private Integer payAmount;
    private Integer finalAmount;
    private OrderAddressSnapshotResponse addressSnapshot;
    private List<OrderItemSnapshotResponse> itemsSnapshot = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime paidAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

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

    public OrderAddressSnapshotResponse getAddressSnapshot() {
        return addressSnapshot;
    }

    public void setAddressSnapshot(OrderAddressSnapshotResponse addressSnapshot) {
        this.addressSnapshot = addressSnapshot;
    }

    public List<OrderItemSnapshotResponse> getItemsSnapshot() {
        return itemsSnapshot;
    }

    public void setItemsSnapshot(List<OrderItemSnapshotResponse> itemsSnapshot) {
        this.itemsSnapshot = itemsSnapshot;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
}
