"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const catalog_1 = require("../../services/catalog");
Page({
    data: {
        title: "商品列表",
        loading: true,
        error: "",
        products: [],
        total: 0,
        categoryId: null,
    },
    onLoad(options) {
        const categoryId = options.categoryId ? Number(options.categoryId) : null;
        const title = typeof options.title === "string" ? decodeURIComponent(options.title) : "商品列表";
        this.setData({
            title,
            categoryId,
        });
        wx.setNavigationBarTitle({
            title,
        });
    },
    onShow() {
        this.loadProducts();
    },
    async loadProducts() {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const result = await (0, catalog_1.fetchProducts)({
                page: 1,
                pageSize: 20,
                categoryId: this.data.categoryId || undefined,
            });
            this.setData({
                loading: false,
                products: result.list,
                total: result.total,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "商品加载失败",
            });
        }
    },
    handleProductTap(event) {
        const { product } = event.detail;
        wx.navigateTo({
            url: `/pages/product-detail/index?id=${product.id}`,
        });
    },
});
