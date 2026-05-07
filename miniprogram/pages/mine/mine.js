const app = getApp();

Page({
  data: {
    user: null,
    isLoggedIn: false,
    loggingIn: false
  },

  onShow() {
    this.syncLoginState();
  },

  syncLoginState() {
    const token = app.globalData.token || wx.getStorageSync("token");
    const user = app.globalData.user || wx.getStorageSync("user");
    this.setData({
      user: token ? user : null,
      isLoggedIn: !!token
    });
  },

  login() {
    if (this.data.loggingIn) {
      return;
    }
    this.setData({ loggingIn: true });
    app.loginWithWeChatProfile().then(
      () => {
        this.syncLoginState();
        wx.showToast({ title: "已登录" });
      },
      (err) => {
        wx.showToast({ title: err.message || "登录失败", icon: "none" });
      }
    ).then(() => {
      this.setData({ loggingIn: false });
    });
  },

  logout() {
    app.logout().then(() => {
      this.syncLoginState();
      wx.showToast({ title: "已退出" });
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
