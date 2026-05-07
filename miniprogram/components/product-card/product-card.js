Component({
  properties: {
    product: Object
  },
  methods: {
    onTap() {
      const id = this.properties.product && this.properties.product.id;
      if (id) {
        wx.navigateTo({ url: `/pages/product-detail/product-detail?id=${id}` });
      }
    }
  }
});
