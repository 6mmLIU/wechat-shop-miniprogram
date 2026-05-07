const { request } = require("../../utils/request");
const app = getApp();

Page({
  data: {
    selectMode: false,
    addresses: []
  },

  onLoad(options) {
    this.setData({ selectMode: options.select === "1" });
  },

  onShow() {
    app.ensureLogin().then(() => this.load());
  },

  async load() {
    this.setData({ addresses: await request("/address/list") });
  },

  select(event) {
    if (!this.data.selectMode) return;
    const id = Number(event.currentTarget.dataset.id);
    wx.setStorageSync("selectedAddress", this.data.addresses.find((item) => item.id === id));
    wx.navigateBack();
  },

  add() {
    wx.navigateTo({ url: "/pages/address-edit/address-edit" });
  },

  edit(event) {
    const id = event.currentTarget.dataset.id;
    const item = this.data.addresses.find((row) => row.id === Number(id));
    wx.setStorageSync("editingAddress", item);
    wx.navigateTo({ url: `/pages/address-edit/address-edit?id=${id}` });
  },

  async setDefault(event) {
    await request(`/address/${event.currentTarget.dataset.id}/default`, { method: "PUT" });
    this.load();
  },

  async remove(event) {
    await request(`/address/${event.currentTarget.dataset.id}`, { method: "DELETE" });
    this.load();
  }
});
