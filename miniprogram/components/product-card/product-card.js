const DEFAULT_COVER = "/assets/products/product-placeholder.png";

Component({
  properties: {
    product: {
      type: Object,
      value: {},
      observer(product) {
        this.setCover(product);
      }
    }
  },
  data: {
    coverSrc: DEFAULT_COVER
  },
  methods: {
    setCover(product = {}) {
      this.setData({ coverSrc: product.mainImage || DEFAULT_COVER });
    },
    onCoverError() {
      if (this.data.coverSrc !== DEFAULT_COVER) {
        this.setData({ coverSrc: DEFAULT_COVER });
      }
    },
    onTap() {
      const id = this.properties.product && this.properties.product.id;
      if (id) {
        wx.navigateTo({ url: `/pages/product-detail/product-detail?id=${id}` });
      }
    }
  }
});
