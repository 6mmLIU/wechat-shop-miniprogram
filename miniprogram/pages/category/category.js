const { request } = require("../../utils/request");

Page({
  data: {
    categories: [],
    parents: [],
    children: [],
    activeParentId: null,
    activeCategoryId: null,
    products: []
  },

  async onShow() {
    await this.loadCategories();
    const pending = wx.getStorageSync("pendingCategoryId");
    if (pending) {
      wx.removeStorageSync("pendingCategoryId");
      this.selectParentById(Number(pending));
    }
  },

  async loadCategories() {
    const categories = await request("/category/list");
    const parents = categories.filter((item) => item.parentId === 0);
    const activeParentId = this.data.activeParentId || (parents[0] && parents[0].id);
    const children = categories.filter((item) => item.parentId === activeParentId);
    const activeCategoryId = this.data.activeCategoryId || (children[0] && children[0].id) || activeParentId;
    this.setData({ categories, parents, children, activeParentId, activeCategoryId });
    this.loadProducts(activeCategoryId);
  },

  selectParent(event) {
    this.selectParentById(Number(event.currentTarget.dataset.id));
  },

  selectParentById(id) {
    const children = this.data.categories.filter((item) => item.parentId === id);
    const activeCategoryId = (children[0] && children[0].id) || id;
    this.setData({ activeParentId: id, children, activeCategoryId });
    this.loadProducts(activeCategoryId);
  },

  selectChild(event) {
    const id = Number(event.currentTarget.dataset.id);
    this.setData({ activeCategoryId: id });
    this.loadProducts(id);
  },

  async loadProducts(categoryId) {
    const page = await request("/product/list", { data: { categoryId, pageSize: 20 } });
    this.setData({ products: page.records });
  }
});
