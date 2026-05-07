const { request } = require("../../utils/request");
const app = getApp();

Page({
  data: {
    tab: "available",
    coupons: [],
    statusText: ["未使用", "已使用", "已过期"]
  },

  onShow() {
    app.ensureLogin().then(() => this.load());
  },

  switchTab(event) {
    this.setData({ tab: event.currentTarget.dataset.tab }, this.load);
  },

  async load() {
    const path = this.data.tab === "available" ? "/coupon/available" : "/coupon/mine";
    const coupons = (await request(path)).map((item) => {
      const type = item.type || item.couponType;
      const value = item.value || item.couponValue;
      return {
        ...item,
        displayValue: type === 2 ? `${Number(value) * 10}折` : `¥${value}`,
        statusName: this.data.statusText[item.status]
      };
    });
    this.setData({ coupons });
  },

  async claim(event) {
    await request(`/coupon/claim/${event.currentTarget.dataset.id}`, { method: "POST" });
    wx.showToast({ title: "领取成功" });
    this.load();
  }
});
