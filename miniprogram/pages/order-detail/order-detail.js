const { request } = require("../../utils/request");

Page({
  data: {
    id: null,
    order: {},
    trace: [],
    statusText: ["待付款", "待发货", "待收货", "已完成", "已取消", "已退款"]
  },

  onLoad(options) {
    this.setData({ id: Number(options.id) });
  },

  onShow() {
    this.load();
  },

  async load() {
    const order = await request(`/order/${this.data.id}`);
    this.setData({
      order: { ...order, statusName: this.data.statusText[order.status] },
      trace: order.logisticsTrace ? order.logisticsTrace.split(";") : []
    });
  },

  async pay() {
    await request(`/order/${this.data.id}/pay`, { method: "POST" });
    this.load();
  },

  async cancel() {
    await request(`/order/${this.data.id}/cancel`, { method: "POST" });
    this.load();
  },

  async receive() {
    await request(`/order/${this.data.id}/receive`, { method: "POST" });
    this.load();
  },

  review(event) {
    wx.navigateTo({ url: `/pages/review-edit/review-edit?orderItemId=${event.currentTarget.dataset.id}` });
  }
});
