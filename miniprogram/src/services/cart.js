"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.fetchCart = fetchCart;
exports.addToCart = addToCart;
exports.updateCartItem = updateCartItem;
exports.deleteCartItem = deleteCartItem;
exports.selectAllCartItems = selectAllCartItems;
exports.buildBuyNowCartState = buildBuyNowCartState;
const request_1 = require("../utils/request");
const product_1 = require("../utils/product");
const catalog_1 = require("./catalog");
function normalizeCartState(state) {
    const items = state.items.map((item) => {
        var _a;
        return ({
            ...item,
            product: {
                ...item.product,
                coverImage: (0, request_1.resolveAssetUrl)(item.product.coverImage),
                images: ((_a = item.product.images) === null || _a === void 0 ? void 0 : _a.map(request_1.resolveAssetUrl)) || [],
            },
            subtotalAmountText: item.product.priceMode === "quote" || item.product.displayPrice <= 0
                ? "待确认"
                : (0, product_1.formatPrice)(item.subtotalAmount),
        });
    });
    return {
        ...state,
        items,
        selectedAmountText: (0, product_1.formatAmount)(state.selectedAmount),
        allSelected: items.length > 0 && items.every((item) => item.selected),
    };
}
async function fetchCart() {
    const state = await (0, request_1.request)({
        url: "/api/app/cart",
        method: "GET",
    });
    return normalizeCartState(state);
}
async function addToCart(payload) {
    const state = await (0, request_1.request)({
        url: "/api/app/cart/items",
        method: "POST",
        data: payload,
    });
    return normalizeCartState(state);
}
async function updateCartItem(productId, payload) {
    const state = await (0, request_1.request)({
        url: `/api/app/cart/items/${productId}`,
        method: "PUT",
        data: payload,
    });
    return normalizeCartState(state);
}
async function deleteCartItem(productId) {
    const state = await (0, request_1.request)({
        url: `/api/app/cart/items/${productId}`,
        method: "DELETE",
    });
    return normalizeCartState(state);
}
async function selectAllCartItems(selected) {
    const state = await (0, request_1.request)({
        url: "/api/app/cart/select-all",
        method: "PUT",
        data: { selected },
    });
    return normalizeCartState(state);
}
async function buildBuyNowCartState(productId, quantity) {
    const product = await (0, catalog_1.fetchProductDetail)(productId);
    return normalizeCartState({
        items: [
            {
                productId: product.id,
                quantity,
                selected: true,
                subtotalAmount: product.priceMode === "quote" || product.displayPrice <= 0 ? 0 : product.displayPrice * quantity,
                product,
            },
        ],
        totalQuantity: quantity,
        selectedQuantity: quantity,
        selectedItemCount: 1,
        selectedAmount: product.priceMode === "quote" || product.displayPrice <= 0 ? 0 : product.displayPrice * quantity,
        selectedQuoteItemCount: product.priceMode === "quote" || product.displayPrice <= 0 ? 1 : 0,
    });
}
