const app = getApp();

Page({
  data: {
    user: null
  },

  onShow() {
    this.setData({ user: app.globalData.user || wx.getStorageSync("user") });
  },

  login() {
    app.ensureLogin().then((user) => {
      this.setData({ user });
      wx.showToast({ title: "已登录" });
    });
  },

  goOrders(event) {
    const status = event.currentTarget.dataset.status;
    wx.navigateTo({ url: `/pages/orders/orders${status === "" ? "" : `?status=${status}`}` });
  },

  goAddress() {
    wx.navigateTo({ url: "/pages/address-list/address-list" });
  },

  goCoupons() {
    wx.navigateTo({ url: "/pages/coupon-list/coupon-list" });
  },

  goFavorites() {
    wx.navigateTo({ url: "/pages/favorite-list/favorite-list" });
  }
});
