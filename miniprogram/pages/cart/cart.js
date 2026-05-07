const { request } = require("../../utils/request");
const app = getApp();

Page({
  data: {
    items: [],
    total: "0.00"
  },

  onShow() {
    app.ensureLogin().then(() => this.load());
  },

  async load() {
    const items = await request("/cart/list");
    const mapped = items.map((item) => {
      const displayPrice = item.skuPrice || item.productPrice;
      return {
        ...item,
        displayPrice,
        subtotal: Number(displayPrice || 0) * item.quantity
      };
    });
    this.setData({ items: mapped }, this.computeTotal);
  },

  computeTotal() {
    const total = this.data.items
      .filter((item) => item.checked === 1)
      .reduce((sum, item) => sum + Number(item.displayPrice || 0) * item.quantity, 0);
    this.setData({ total: total.toFixed(2) });
  },

  async toggleChecked(event) {
    const id = Number(event.currentTarget.dataset.id);
    const item = this.data.items.find((row) => row.id === id);
    await request("/cart/update", { method: "PUT", data: { id, checked: item.checked === 1 ? 0 : 1 } });
    this.load();
  },

  async changeQty(event) {
    const id = Number(event.currentTarget.dataset.id);
    const delta = Number(event.currentTarget.dataset.delta);
    const item = this.data.items.find((row) => row.id === id);
    const quantity = Math.max(1, item.quantity + delta);
    await request("/cart/update", { method: "PUT", data: { id, quantity } });
    this.load();
  },

  checkout() {
    const selected = this.data.items.filter((item) => item.checked === 1);
    if (!selected.length) {
      wx.showToast({ title: "请选择商品", icon: "none" });
      return;
    }
    const payload = selected.map((item) => ({
      cartId: item.id,
      productId: item.productId,
      skuId: item.skuId,
      quantity: item.quantity,
      name: item.productName,
      image: item.productImage,
      price: item.displayPrice,
      spec: item.specValue || ""
    }));
    wx.navigateTo({ url: `/pages/order-confirm/order-confirm?fromCart=1&items=${encodeURIComponent(JSON.stringify(payload))}` });
  },

  goHome() {
    wx.switchTab({ url: "/pages/home/home" });
  }
});
