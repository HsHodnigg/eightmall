"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.formatPrice = formatPrice;
exports.formatAmount = formatAmount;
exports.buildProductSubtitle = buildProductSubtitle;
function formatPrice(price, priceMode) {
    if (priceMode === "quote" || price <= 0) {
        return "价格面议";
    }
    return `¥${(price / 100).toFixed(2)}`;
}
function formatAmount(price) {
    return `¥${(price / 100).toFixed(2)}`;
}
function buildProductSubtitle(product) {
    return product.subtitle || product.summary || "精选收纳方案";
}
