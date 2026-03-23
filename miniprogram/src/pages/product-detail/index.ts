import { fetchProductDetail } from "../../services/catalog";
import { addToCart } from "../../services/cart";
import type { ProductItem } from "../../types/catalog";
import { requireLogin } from "../../utils/auth";

interface ProductDetailPageData {
  loading: boolean;
  error: string;
  product: ProductItem | null;
  quantity: number;
  currentImage: number;
  isStandardProduct: boolean;
  priceText: string;
  serviceTags: string[];
}

interface ProductDetailPageInstance {
  data: ProductDetailPageData;
  setData(data: Partial<ProductDetailPageData>): void;
  loadProduct(productId: number): Promise<void>;
  ensureProduct(): ProductItem | null;
  formatPrice(product: ProductItem): string;
  buildServiceTags(product: ProductItem): string[];
}

function clampQuantity(quantity: number) {
  if (!Number.isFinite(quantity) || quantity < 1) {
    return 1;
  }
  return Math.min(quantity, 99);
}

Page({
  data: {
    loading: true,
    error: "",
    product: null,
    quantity: 1,
    currentImage: 0,
    isStandardProduct: true,
    priceText: "",
    serviceTags: [],
  },

  onLoad(this: ProductDetailPageInstance, options: Record<string, string>) {
    const productId = options.id ? Number(options.id) : 0;
    if (!productId) {
      this.setData({
        loading: false,
        error: "商品参数缺失",
      });
      return;
    }
    void this.loadProduct(productId);
  },

  async loadProduct(this: ProductDetailPageInstance, productId: number) {
    this.setData({
      loading: true,
      error: "",
    });
    try {
      const product = await fetchProductDetail(productId);
      const isStandardProduct = product.productType !== "custom";
      const priceText = this.formatPrice(product);
      const serviceTags = this.buildServiceTags(product);
      this.setData({
        loading: false,
        product,
        currentImage: 0,
        isStandardProduct,
        priceText,
        serviceTags,
      });
      wx.setNavigationBarTitle({
        title: product.name,
      });
    } catch (error) {
      this.setData({
        loading: false,
        error: error instanceof Error ? error.message : "商品加载失败",
      });
    }
  },

  formatPrice(this: ProductDetailPageInstance, product: ProductItem): string {
    const priceDisplayMode = product.priceDisplayMode || "fixed";
    const price = (product.displayPrice / 100).toFixed(2);
    
    if (priceDisplayMode === "quote") {
      return "价格面议";
    }
    if (priceDisplayMode === "starting_from") {
      return `¥${price}起`;
    }
    return `¥${price}`;
  },

  buildServiceTags(this: ProductDetailPageInstance, product: ProductItem): string[] {
    const tags: string[] = [];
    if (product.measureRequired) {
      tags.push("需上门量尺");
    }
    if (product.installRequired) {
      tags.push("包安装");
    }
    return tags;
  },

  ensureProduct(this: ProductDetailPageInstance) {
    if (!this.data.product) {
      wx.showToast({
        title: "商品信息尚未加载完成",
        icon: "none",
      });
      return null;
    }
    return this.data.product;
  },

  handleSwiperChange(this: ProductDetailPageInstance, event: WechatMiniprogram.CustomEvent<{ current: number }>) {
    this.setData({
      currentImage: event.detail.current,
    });
  },

  decreaseQuantity(this: ProductDetailPageInstance) {
    this.setData({
      quantity: clampQuantity(this.data.quantity - 1),
    });
  },

  increaseQuantity(this: ProductDetailPageInstance) {
    this.setData({
      quantity: clampQuantity(this.data.quantity + 1),
    });
  },

  handleQuantityInput(this: ProductDetailPageInstance, event: WechatMiniprogram.Input) {
    this.setData({
      quantity: clampQuantity(Number(event.detail.value)),
    });
  },

  handleQuantityBlur(this: ProductDetailPageInstance) {
    this.setData({
      quantity: clampQuantity(this.data.quantity),
    });
  },

  handleAddCart(this: ProductDetailPageInstance) {
    const product = this.ensureProduct();
    if (!product) {
      return;
    }
    const redirect = `/pages/product-detail/index?id=${product.id}`;
    if (!requireLogin(redirect)) {
      return;
    }
    void addToCart({
      productId: product.id,
      quantity: this.data.quantity,
    })
      .then(() => {
        wx.showToast({
          title: "已加入购物车",
          icon: "success",
        });
      })
      .catch((error) => {
        wx.showToast({
          title: error instanceof Error ? error.message : "加入购物车失败",
          icon: "none",
        });
      });
  },

  handleBuyNow(this: ProductDetailPageInstance) {
    const product = this.ensureProduct();
    if (!product) {
      return;
    }
    const target = `/pages/checkout/index?source=buy_now&productId=${product.id}&quantity=${this.data.quantity}`;
    if (!requireLogin(target)) {
      return;
    }
    wx.navigateTo({
      url: target,
    });
  },

  handleContactMerchant(this: ProductDetailPageInstance) {
    const product = this.ensureProduct();
    if (!product) {
      return;
    }
    wx.showModal({
      title: "联系商家",
      content: `可先围绕“${product.name}”咨询尺寸、材质、交期和安装方式。`,
      showCancel: false,
    });
  },

  handleGetQuote(this: ProductDetailPageInstance) {
    const product = this.ensureProduct();
    if (!product) {
      return;
    }
    const redirect = `/pages/demand-form/index?productId=${product.id}&productName=${encodeURIComponent(product.name)}`;
    if (!requireLogin(redirect)) {
      return;
    }
    wx.navigateTo({
      url: redirect,
    });
  },

  handleBookMeasure(this: ProductDetailPageInstance) {
    const product = this.ensureProduct();
    if (!product) {
      return;
    }
    wx.showToast({
      title: "功能即将上线",
      icon: "none",
    });
  },

  goCustomParams() {
    wx.showToast({
      title: "定制参数入口待后续任务接入",
      icon: "none",
    });
  },
});
