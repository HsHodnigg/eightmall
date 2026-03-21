import { fetchProducts } from "../../services/catalog";
import type { ProductItem } from "../../types/catalog";

interface ProductListPageData {
  title: string;
  loading: boolean;
  error: string;
  products: ProductItem[];
  total: number;
  categoryId: number | null;
}

interface ProductListPageInstance {
  data: ProductListPageData;
  setData(data: Partial<ProductListPageData>): void;
  loadProducts(): Promise<void>;
}

Page({
  data: {
    title: "商品列表",
    loading: true,
    error: "",
    products: [],
    total: 0,
    categoryId: null,
  },

  onLoad(this: ProductListPageInstance, options: Record<string, string>) {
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

  onShow(this: ProductListPageInstance) {
    this.loadProducts();
  },

  async loadProducts(this: ProductListPageInstance) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const result = await fetchProducts({
        page: 1,
        pageSize: 20,
        categoryId: this.data.categoryId || undefined,
      });
      this.setData({
        loading: false,
        products: result.list,
        total: result.total,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "商品加载失败",
      });
    }
  },

  handleProductTap(event: WechatMiniprogram.CustomEvent<{ product: ProductItem }>) {
    const { product } = event.detail;
    wx.navigateTo({
      url: `/pages/product-detail/index?id=${product.id}`,
    });
  },
});
