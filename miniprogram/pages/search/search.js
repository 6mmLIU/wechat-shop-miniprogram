const { request } = require("../../utils/request");

Page({
  data: {
    keyword: "",
    sort: "sales",
    products: []
  },

  onLoad() {
    this.search();
  },

  onInput(event) {
    this.setData({ keyword: event.detail.value });
  },

  setSort(event) {
    this.setData({ sort: event.currentTarget.dataset.sort }, this.search);
  },

  async search() {
    const page = await request("/product/list", { data: { keyword: this.data.keyword, sort: this.data.sort, pageSize: 20 } });
    this.setData({ products: page.records });
  }
});
