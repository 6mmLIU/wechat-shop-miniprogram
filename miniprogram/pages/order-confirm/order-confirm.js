const { request } = require("../../utils/request");
const app = getApp();

Page({
  data: {
    fromCart: false,
    items: [],
    address: null,
    coupons: [],
    couponLabels: ["不使用优惠券"],
    selectedCoupon: null,
    total: "0.00",
    freight: "0.00",
    discount: "0.00",
    payAmount: "0.00"
  },

  onLoad(options) {
    const items = JSON.parse(decodeURIComponent(options.items || "[]"));
    this.setData({ items, fromCart: options.fromCart === "1" }, this.compute);
    app.ensureLogin().then(() => this.loadContext());
  },

  onShow() {
    const selected = wx.getStorageSync("selectedAddress");
    if (selected) {
      wx.removeStorageSync("selectedAddress");
      this.setData({ address: selected });
    }
  },

  async loadContext() {
    const addresses = await request("/address/list");
    const address = this.data.address || addresses.find((item) => item.isDefault === 1) || addresses[0] || null;
    const coupons = await request("/coupon/usable", { data: { amount: this.data.total } });
    this.setData({
      address,
      coupons,
      couponLabels: ["不使用优惠券"].concat(coupons.map((item) => item.couponName))
    });
  },

  compute() {
    const totalNumber = this.data.items.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1), 0);
    const freightNumber = totalNumber >= 99 ? 0 : 10;
    let discountNumber = 0;
    const coupon = this.data.selectedCoupon;
    if (coupon) {
      discountNumber = coupon.couponType === 1 ? Number(coupon.couponValue) : totalNumber * (1 - Number(coupon.couponValue));
    }
    const payNumber = Math.max(0, totalNumber + freightNumber - discountNumber);
    this.setData({
      total: totalNumber.toFixed(2),
      freight: freightNumber.toFixed(2),
      discount: discountNumber.toFixed(2),
      payAmount: payNumber.toFixed(2)
    });
  },

  chooseAddress() {
    wx.navigateTo({ url: "/pages/address-list/address-list?select=1" });
  },

  selectCoupon(event) {
    const index = Number(event.detail.value);
    this.setData({ selectedCoupon: index === 0 ? null : this.data.coupons[index - 1] }, this.compute);
  },

  async submit() {
    if (!this.data.address) {
      wx.showToast({ title: "请选择地址", icon: "none" });
      return;
    }
    const order = await request("/order/create", {
      method: "POST",
      data: {
        addressId: this.data.address.id,
        userCouponId: this.data.selectedCoupon && this.data.selectedCoupon.id,
        fromCart: this.data.fromCart,
        items: this.data.items.map((item) => ({
          productId: item.productId,
          skuId: item.skuId,
          quantity: item.quantity,
          cartId: item.cartId
        }))
      }
    });
    wx.showModal({
      title: "模拟支付",
      content: `确认支付 ¥${order.payAmount}？`,
      success: async (res) => {
        if (res.confirm) {
          await request(`/order/${order.id}/pay`, { method: "POST" });
          wx.redirectTo({ url: `/pages/order-detail/order-detail?id=${order.id}` });
        } else {
          wx.redirectTo({ url: `/pages/order-detail/order-detail?id=${order.id}` });
        }
      }
    });
  }
});
