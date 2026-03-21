import { fetchCategories } from "../../services/catalog";
import type { CategoryItem } from "../../types/catalog";

interface CategoryPageData {
  loading: boolean;
  error: string;
  categories: CategoryItem[];
}

interface CategoryPageInstance {
  data: CategoryPageData;
  setData(data: Partial<CategoryPageData>): void;
  loadCategories(): Promise<void>;
}

Page({
  data: {
    loading: true,
    error: "",
    categories: [],
  },

  onShow(this: CategoryPageInstance) {
    this.loadCategories();
  },

  async loadCategories(this: CategoryPageInstance) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const categories = await fetchCategories();
      this.setData({
        loading: false,
        categories,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "分类加载失败",
      });
    }
  },

  goProductList(event: WechatMiniprogram.BaseEvent<{ id: number; name: string }>) {
    const { id, name } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/product-list/index?categoryId=${id}&title=${encodeURIComponent(name)}`,
    });
  },
});
