"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const catalog_1 = require("../../services/catalog");
Page({
    data: {
        loading: true,
        error: "",
        categories: [],
    },
    onShow() {
        this.loadCategories();
    },
    async loadCategories() {
        this.setData({
            loading: true,
            error: "",
        });
        try {
            const categories = await (0, catalog_1.fetchCategories)();
            this.setData({
                loading: false,
                categories,
            });
        }
        catch (error) {
            this.setData({
                loading: false,
                error: error instanceof Error ? error.message : "分类加载失败",
            });
        }
    },
    goProductList(event) {
        const { id, name } = event.currentTarget.dataset;
        wx.navigateTo({
            url: `/pages/product-list/index?categoryId=${id}&title=${encodeURIComponent(name)}`,
        });
    },
});
