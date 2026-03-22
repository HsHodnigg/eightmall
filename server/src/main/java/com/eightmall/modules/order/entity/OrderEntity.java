package com.eightmall.modules.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eightmall.common.typehandler.OrderAddressSnapshotTypeHandler;
import com.eightmall.common.typehandler.OrderItemsSnapshotTypeHandler;
import com.eightmall.modules.order.dto.OrderAddressSnapshotResponse;
import com.eightmall.modules.order.dto.OrderItemSnapshotResponse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单实体。
 */
@TableName(value = "orders", autoResultMap = true)
public class OrderEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private String status;

    private String source;

    private Integer itemCount;

    private Integer displayAmount;

    private Integer totalAmount;

    private Integer freightAmount;

    private Integer finalAmount;

    private Integer payAmount;

    private String remark;

    private String customFormData;

    private Boolean needManualConfirm;

    @TableField(typeHandler = OrderAddressSnapshotTypeHandler.class)
    private OrderAddressSnapshotResponse addressSnapshot;

    @TableField(typeHandler = OrderItemsSnapshotTypeHandler.class)
    private List<OrderItemSnapshotResponse> itemsSnapshot = new ArrayList<>();

    private String contactSnapshot;

    private LocalDateTime paidAt;

    private LocalDateTime shippedAt;

    private LocalDateTime completedAt;

    private LocalDateTime cancelledAt;

    private String cancelReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Integer getItemCount() {
        return itemCount;
    }

    public void setItemCount(Integer itemCount) {
        this.itemCount = itemCount;
    }

    public Integer getDisplayAmount() {
        return displayAmount;
    }

    public void setDisplayAmount(Integer displayAmount) {
        this.displayAmount = displayAmount;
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

    public Integer getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(Integer finalAmount) {
        this.finalAmount = finalAmount;
    }

    public Integer getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(Integer payAmount) {
        this.payAmount = payAmount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCustomFormData() {
        return customFormData;
    }

    public void setCustomFormData(String customFormData) {
        this.customFormData = customFormData;
    }

    public Boolean getNeedManualConfirm() {
        return needManualConfirm;
    }

    public void setNeedManualConfirm(Boolean needManualConfirm) {
        this.needManualConfirm = needManualConfirm;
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

    public String getContactSnapshot() {
        return contactSnapshot;
    }

    public void setContactSnapshot(String contactSnapshot) {
        this.contactSnapshot = contactSnapshot;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getShippedAt() {
        return shippedAt;
    }

    public void setShippedAt(LocalDateTime shippedAt) {
        this.shippedAt = shippedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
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
}
