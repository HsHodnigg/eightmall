import { fetchCurrentUser } from "../../services/auth";
import { fetchCategories, fetchProducts } from "../../services/catalog";
import { clearSession, getStoredToken, getStoredUser } from "../../utils/auth";
import type { AppUserProfile } from "../../types/auth";
import type { CategoryItem, ProductItem } from "../../types/catalog";

interface HomePageData {
  userReady: boolean;
  contentLoading: boolean;
  hasLogin: boolean;
  user: AppUserProfile | null;
  categories: CategoryItem[];
  recommendedProducts: ProductItem[];
  productCount: number;
  categoryError: string;
  productError: string;
}

interface HomePageInstance {
  data: HomePageData;
  setData(data: Partial<HomePageData>): void;
  loadContent(): Promise<void>;
}

Page({
  data: {
    userReady: false,
    contentLoading: true,
    hasLogin: false,
    user: null,
    categories: [],
    recommendedProducts: [],
    productCount: 0,
    categoryError: "",
    productError: "",
  },

  async onShow(this: HomePageInstance) {
    const token = getStoredToken();
    const user = getStoredUser();
    if (!token || !user) {
      this.setData({
        userReady: true,
        hasLogin: false,
        user: null,
      });
    } else {
      this.setData({
        userReady: false,
        hasLogin: true,
        user,
      });

      try {
        const currentUser = await fetchCurrentUser();
        this.setData({
          userReady: true,
          hasLogin: true,
          user: currentUser,
        });
      } catch (error) {
        clearSession();
        this.setData({
          userReady: true,
          hasLogin: false,
          user: null,
        });
      }
    }

    await this.loadContent();
  },

  async loadContent(this: HomePageInstance) {
    this.setData({
      contentLoading: true,
      categoryError: "",
      productError: "",
    });

    try {
      const [categories, productPage] = await Promise.all([
        fetchCategories(),
        fetchProducts({ page: 1, pageSize: 4 }),
      ]);
      this.setData({
        contentLoading: false,
        categories,
        recommendedProducts: productPage.list,
        productCount: productPage.total,
      });
    } catch (error) {
      const message = error instanceof Error ? error.message : "加载失败，请稍后再试";
      this.setData({
        contentLoading: false,
        categoryError: message,
        productError: message,
      });
    }
  },

  goCategoryPage() {
    wx.navigateTo({
      url: "/pages/category/index",
    });
  },

  goProductListByCategory(event: WechatMiniprogram.BaseEvent<{ id: number; name: string }>) {
    const { id, name } = event.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/product-list/index?categoryId=${id}&title=${encodeURIComponent(name)}`,
    });
  },

  goAllProducts() {
    wx.navigateTo({
      url: "/pages/product-list/index?title=全部商品",
    });
  },

  handleProductTap(event: WechatMiniprogram.CustomEvent<{ product: ProductItem }>) {
    const { product } = event.detail;
    wx.navigateTo({
      url: `/pages/product-detail/index?id=${product.id}`,
    });
  },

  goLogin() {
    wx.navigateTo({
      url: "/pages/login/index",
    });
  },

  goCheckout() {
    wx.navigateTo({
      url: "/pages/checkout/index",
    });
  },

  goCart() {
    wx.navigateTo({
      url: "/pages/cart/index",
    });
  },

  goAddress() {
    wx.navigateTo({
      url: "/pages/address/index",
    });
  },

  goOrders() {
    wx.navigateTo({
      url: "/pages/order-list/index",
    });
  },

  goProfile() {
    wx.navigateTo({
      url: "/pages/profile/index",
    });
  },

  handleLogout(this: HomePageInstance) {
    clearSession();
    this.setData({
      hasLogin: false,
      user: null,
    });
    wx.showToast({
      title: "已退出登录",
      icon: "success",
    });
  },
});
