App({
  globalData: {
    apiBase: "http://localhost:8080/api",
    token: wx.getStorageSync("token") || "",
    user: wx.getStorageSync("user") || null
  },

  ensureLogin() {
    if (this.globalData.token) {
      return Promise.resolve(this.globalData.user);
    }
    return new Promise((resolve, reject) => {
      wx.login({
        success: ({ code }) => {
          wx.request({
            url: `${this.globalData.apiBase}/user/login`,
            method: "POST",
            data: { code: code || `demo_${Date.now()}` },
            success: (res) => {
              const body = res.data || {};
              if (body.code === 0) {
                this.globalData.token = body.data.token;
                this.globalData.user = body.data.user;
                wx.setStorageSync("token", body.data.token);
                wx.setStorageSync("user", body.data.user);
                resolve(body.data.user);
              } else {
                reject(new Error(body.message || "登录失败"));
              }
            },
            fail: reject
          });
        },
        fail: reject
      });
    });
  }
});
