const { request } = require("../../utils/request");
const app = getApp();

Page({
  data: {
    products: []
  },

  onShow() {
    app.ensureLogin().then(() => this.load());
  },

  async load() {
    this.setData({ products: await request("/favorite/list") });
  }
});
