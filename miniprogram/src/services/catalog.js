"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.fetchCategories = fetchCategories;
exports.fetchProducts = fetchProducts;
exports.fetchProductDetail = fetchProductDetail;
const request_1 = require("../utils/request");
const product_1 = require("../utils/product");
function normalizeProduct(product) {
    const subtitleText = (0, product_1.buildProductSubtitle)(product);
    const descriptionText = product.description || product.summary || subtitleText;
    const customSummary = product.supportsCustom
        ? product.needManualConfirm
            ? "该商品支持定制，方案需与商家确认后报价。"
            : "该商品支持定制，可继续补充定制参数能力。"
        : "当前商品为标准款，后续可按业务扩展个性化能力。";
    return {
        ...product,
        coverImage: (0, request_1.resolveAssetUrl)(product.coverImage),
        images: product.images.map(request_1.resolveAssetUrl),
        displayPriceText: (0, product_1.formatPrice)(product.displayPrice, product.priceMode),
        subtitleText,
        descriptionText,
        customSummary,
    };
}
function fetchCategories() {
    return (0, request_1.request)({
        url: "/api/app/categories",
        method: "GET",
        auth: false,
        skipAuthRedirect: true,
    });
}
async function fetchProducts(params = {}) {
    const result = await (0, request_1.request)({
        url: "/api/app/products",
        method: "GET",
        data: params,
        auth: false,
        skipAuthRedirect: true,
    });
    return {
        ...result,
        list: result.list.map(normalizeProduct),
    };
}
async function fetchProductDetail(id) {
    const result = await (0, request_1.request)({
        url: `/api/app/products/${id}`,
        method: "GET",
        auth: false,
        skipAuthRedirect: true,
    });
    return normalizeProduct(result);
}
