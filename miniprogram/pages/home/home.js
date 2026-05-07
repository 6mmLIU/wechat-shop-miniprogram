const { request } = require("../../utils/request");

Page({
  data: {
    banners: [],
    categories: [],
    parents: [],
    products: []
  },

  onLoad() {
    this.load();
  },

  async load() {
    const [banners, categories, productPage] = await Promise.all([
      request("/banner/list"),
      request("/category/list"),
      request("/product/list", { data: { recommend: 1, pageSize: 8 } })
    ]);
    this.setData({
      banners,
      categories,
      parents: categories.filter((item) => item.parentId === 0),
      products: productPage.records
    });
  },

  goSearch() {
    wx.navigateTo({ url: "/pages/search/search" });
  },

  openCategory(event) {
    wx.switchTab({ url: "/pages/category/category" });
    wx.setStorageSync("pendingCategoryId", event.currentTarget.dataset.id);
  }
});
