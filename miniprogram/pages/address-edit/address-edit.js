const { request } = require("../../utils/request");

Page({
  data: {
    id: null,
    form: {}
  },

  onLoad(options) {
    const editing = wx.getStorageSync("editingAddress");
    wx.removeStorageSync("editingAddress");
    this.setData({ id: options.id || null, form: editing || {} });
  },

  async submit(event) {
    const values = event.detail.value;
    const data = { ...values, isDefault: values.isDefault && values.isDefault.length ? 1 : 0 };
    if (this.data.id) {
      await request(`/address/${this.data.id}`, { method: "PUT", data });
    } else {
      await request("/address", { method: "POST", data });
    }
    wx.navigateBack();
  }
});
