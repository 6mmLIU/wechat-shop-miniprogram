const { request } = require("../../utils/request");
const app = getApp();

Page({
  data: {
    status: "",
    tabs: [
      { label: "全部", value: "" },
      { label: "待付款", value: "0" },
      { label: "待发货", value: "1" },
      { label: "待收货", value: "2" },
      { label: "已完成", value: "3" }
    ],
    statusText: ["待付款", "待发货", "待收货", "已完成", "已取消", "已退款"],
    orders: []
  },

  onLoad(options) {
    this.setData({ status: options.status || "" });
  },

  onShow() {
    app.ensureLogin().then(() => this.load());
  },

  async load() {
    const data = this.data.status === "" ? {} : { status: this.data.status };
    const page = await request("/order/list", { data });
    const orders = page.records.map((item) => ({ ...item, statusName: this.data.statusText[item.status] }));
    this.setData({ orders });
  },

  switchStatus(event) {
    this.setData({ status: event.currentTarget.dataset.status }, this.load);
  },

  detail(event) {
    wx.navigateTo({ url: `/pages/order-detail/order-detail?id=${event.currentTarget.dataset.id}` });
  },

  async pay(event) {
    await request(`/order/${event.currentTarget.dataset.id}/pay`, { method: "POST" });
    this.load();
  },

  async receive(event) {
    await request(`/order/${event.currentTarget.dataset.id}/receive`, { method: "POST" });
    this.load();
  }
});
