const { request } = require("../../utils/request");
const { DEFAULT_PRODUCT_IMAGE, resolveProductImage } = require("../../utils/image");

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
    const items = (order.items || []).map((item) => ({
      ...item,
      productImage: resolveProductImage(item.productImage, item.productId)
    }));
    this.setData({
      order: { ...order, items, statusName: this.data.statusText[order.status] },
      trace: order.logisticsTrace ? order.logisticsTrace.split(";") : []
    });
  },

  onOrderImageError(event) {
    const index = Number(event.currentTarget.dataset.index);
    const items = (this.data.order.items || []).map((item, currentIndex) => (
      currentIndex === index
        ? { ...item, productImage: resolveProductImage("", item.productId) || DEFAULT_PRODUCT_IMAGE }
        : item
    ));
    this.setData({ order: { ...this.data.order, items } });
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
