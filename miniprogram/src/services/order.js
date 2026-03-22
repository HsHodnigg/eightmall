"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.previewOrder = previewOrder;
exports.createOrder = createOrder;
exports.mockPayOrder = mockPayOrder;
exports.fetchOrders = fetchOrders;
exports.fetchOrderDetail = fetchOrderDetail;
const request_1 = require("../utils/request");
const product_1 = require("../utils/product");
function formatOrderStatus(status) {
    switch (status) {
        case "pending_payment":
            return "待支付";
        case "paid":
            return "已支付";
        case "shipped":
            return "已发货";
        case "completed":
            return "已完成";
        case "cancelled":
            return "已取消";
        default:
            return status;
    }
}
function formatOrderSource(source) {
    return source === "cart" ? "购物车下单" : "立即购买";
}
function formatOrderTime(value) {
    if (!value) {
        return "";
    }
    return value.replace("T", " ").slice(0, 19);
}
function normalizeSettlement(settlement) {
    return {
        ...settlement,
        items: settlement.items.map((item) => ({
            ...item,
            displayPriceText: (0, product_1.formatPrice)(item.displayPrice, item.priceMode),
            subtotalAmountText: (0, product_1.formatAmount)(item.subtotalAmount),
        })),
        totalAmountText: (0, product_1.formatAmount)(settlement.totalAmount),
        freightAmountText: (0, product_1.formatAmount)(settlement.freightAmount),
        payAmountText: (0, product_1.formatAmount)(settlement.payAmount),
        finalAmountText: (0, product_1.formatAmount)(settlement.finalAmount),
    };
}
function normalizeOrder(order) {
    const settlement = normalizeSettlement(order);
    return {
        ...order,
        ...settlement,
        statusText: formatOrderStatus(order.status),
        sourceText: formatOrderSource(order.source),
        createdAtText: formatOrderTime(order.createdAt),
        paidAtText: formatOrderTime(order.paidAt),
    };
}
async function previewOrder(payload) {
    const settlement = await (0, request_1.request)({
        url: "/api/app/orders/preview",
        method: "POST",
        data: payload,
    });
    return normalizeSettlement(settlement);
}
async function createOrder(payload) {
    const order = await (0, request_1.request)({
        url: "/api/app/orders",
        method: "POST",
        data: payload,
    });
    return normalizeOrder(order);
}
async function mockPayOrder(orderId) {
    const order = await (0, request_1.request)({
        url: `/api/app/orders/${orderId}/pay`,
        method: "POST",
    });
    return normalizeOrder(order);
}
async function fetchOrders(params = {}) {
    const query = params.status ? `?status=${encodeURIComponent(params.status)}` : "";
    const orders = await (0, request_1.request)({
        url: `/api/app/orders${query}`,
        method: "GET",
    });
    return orders.map(normalizeOrder);
}
async function fetchOrderDetail(orderId) {
    const order = await (0, request_1.request)({
        url: `/api/app/orders/${orderId}`,
        method: "GET",
    });
    return normalizeOrder(order);
}
