const { request } = require("../../utils/request");
const app = getApp();
const DEFAULT_PRODUCT_IMAGE = "/assets/products/product-placeholder.png";

function getProductImages(product = {}) {
  const images = product.images && product.images.length ? product.images : [{ imageUrl: product.mainImage }];
  return images.map((item) => ({
    ...item,
    imageUrl: item.imageUrl || DEFAULT_PRODUCT_IMAGE
  }));
}

Page({
  data: {
    id: null,
    product: {},
    images: [],
    detailImages: [],
    skuId: 0,
    activePrice: "0.00",
    activeStock: 0,
    favorite: false,
    reviews: []
  },

  onLoad(options) {
    this.setData({ id: Number(options.id) });
    this.load();
  },

  async load() {
    const product = await request(`/product/${this.data.id}`);
    const firstSku = product.skus && product.skus[0];
    const images = getProductImages(product);
    this.setData({
      product,
      images,
      detailImages: images.slice(1),
      skuId: firstSku ? firstSku.id : 0,
      activePrice: firstSku && firstSku.price ? firstSku.price : product.price,
      activeStock: firstSku ? Math.min(firstSku.stock, product.stock) : product.stock
    });
    request(`/review/product/${this.data.id}`).then((res) => this.setData({ reviews: res.page.records.slice(0, 3) }));
    if (app.globalData.token) {
      request(`/favorite/check/${this.data.id}`).then((res) => this.setData({ favorite: res.favorite })).catch(() => {});
    }
  },

  selectSku(event) {
    const skuId = Number(event.currentTarget.dataset.id);
    const sku = this.data.product.skus.find((item) => item.id === skuId);
    this.setData({
      skuId,
      activePrice: sku.price || this.data.product.price,
      activeStock: Math.min(sku.stock, this.data.product.stock)
    });
  },

  onGalleryImageError(event) {
    const index = Number(event.currentTarget.dataset.index);
    const images = this.data.images.map((item, currentIndex) => (
      currentIndex === index ? { ...item, imageUrl: DEFAULT_PRODUCT_IMAGE } : item
    ));
    this.setData({ images, detailImages: images.slice(1) });
  },

  async addCart() {
    await app.ensureLogin();
    await request("/cart/add", { method: "POST", data: { productId: this.data.id, skuId: this.data.skuId, quantity: 1 } });
    wx.showToast({ title: "已加入购物车" });
  },

  async toggleFavorite() {
    await app.ensureLogin();
    const res = await request("/favorite/toggle", { method: "POST", data: { productId: this.data.id } });
    this.setData({ favorite: res.favorite });
  },

  async buyNow() {
    await app.ensureLogin();
    const sku = (this.data.product.skus || []).find((item) => item.id === this.data.skuId);
    const payload = [{
      productId: this.data.id,
      skuId: this.data.skuId,
      quantity: 1,
      name: this.data.product.name,
      image: this.data.product.mainImage || DEFAULT_PRODUCT_IMAGE,
      price: this.data.activePrice,
      spec: sku ? sku.specValue : ""
    }];
    wx.navigateTo({ url: `/pages/order-confirm/order-confirm?items=${encodeURIComponent(JSON.stringify(payload))}` });
  }
});
