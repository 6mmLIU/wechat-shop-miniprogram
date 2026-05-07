const { request } = require("../../utils/request");

Page({
  data: {
    orderItemId: null,
    rating: 5,
    content: "",
    starList: [1, 2, 3, 4, 5]
  },

  onLoad(options) {
    this.setData({ orderItemId: Number(options.orderItemId) });
  },

  setRating(event) {
    this.setData({ rating: Number(event.currentTarget.dataset.score) });
  },

  inputContent(event) {
    this.setData({ content: event.detail.value });
  },

  async submit() {
    await request("/review", {
      method: "POST",
      data: {
        orderItemId: this.data.orderItemId,
        rating: this.data.rating,
        content: this.data.content
      }
    });
    wx.showToast({ title: "评价成功" });
    setTimeout(() => wx.navigateBack(), 500);
  }
});
