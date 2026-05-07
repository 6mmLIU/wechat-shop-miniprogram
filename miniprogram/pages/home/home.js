const { request } = require("../../utils/request");
const { DEFAULT_BANNER_IMAGE, resolveBannerImage } = require("../../utils/image");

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
    const safeBanners = (banners && banners.length ? banners : [{ id: "default", title: "春季数码焕新", imageUrl: DEFAULT_BANNER_IMAGE }])
      .map((item) => ({ ...item, imageUrl: resolveBannerImage(item.imageUrl) }));
    this.setData({
      banners: safeBanners,
      categories,
      parents: categories.filter((item) => item.parentId === 0),
      products: productPage.records
    });
  },

  onBannerImageError(event) {
    const index = Number(event.currentTarget.dataset.index);
    const banners = this.data.banners.map((item, currentIndex) => (
      currentIndex === index ? { ...item, imageUrl: DEFAULT_BANNER_IMAGE } : item
    ));
    this.setData({ banners });
  },

  goSearch() {
    wx.navigateTo({ url: "/pages/search/search" });
  },

  openCategory(event) {
    wx.switchTab({ url: "/pages/category/category" });
    wx.setStorageSync("pendingCategoryId", event.currentTarget.dataset.id);
  }
});
