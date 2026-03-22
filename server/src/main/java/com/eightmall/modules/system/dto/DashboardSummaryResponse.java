package com.eightmall.modules.system.dto;

/**
 * 工作台汇总数据响应 DTO。
 */
public class DashboardSummaryResponse {

    private long totalProducts;

    private long publishedProducts;

    private long totalOrders;

    private long pendingPaymentOrders;

    private long paidOrders;

    private long recentSevenDaysAmount;

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getPublishedProducts() {
        return publishedProducts;
    }

    public void setPublishedProducts(long publishedProducts) {
        this.publishedProducts = publishedProducts;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public long getPendingPaymentOrders() {
        return pendingPaymentOrders;
    }

    public void setPendingPaymentOrders(long pendingPaymentOrders) {
        this.pendingPaymentOrders = pendingPaymentOrders;
    }

    public long getPaidOrders() {
        return paidOrders;
    }

    public void setPaidOrders(long paidOrders) {
        this.paidOrders = paidOrders;
    }

    public long getRecentSevenDaysAmount() {
        return recentSevenDaysAmount;
    }

    public void setRecentSevenDaysAmount(long recentSevenDaysAmount) {
        this.recentSevenDaysAmount = recentSevenDaysAmount;
    }
}
