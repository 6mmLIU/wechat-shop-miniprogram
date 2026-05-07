App({
  globalData: {
    apiBase: "http://localhost:8080/api",
    token: wx.getStorageSync("token") || "",
    user: wx.getStorageSync("user") || null
  },

  ensureLogin(options = {}) {
    if (this.globalData.token && !options.force) {
      if (!this.globalData.user) {
        return this.fetchProfile().catch(() => this.login(options.profile));
      }
      return Promise.resolve(this.globalData.user);
    }
    return this.login(options.profile);
  },

  loginWithWeChatProfile() {
    return this.getWeChatProfile().then((profile) => this.ensureLogin({ force: true, profile }));
  },

  login(profile = {}) {
    if (this.loginPromise) {
      return this.loginPromise;
    }
    this.loginPromise = new Promise((resolve, reject) => {
      wx.login({
        success: ({ code }) => {
          if (!code) {
            reject(new Error("微信登录凭证为空"));
            return;
          }
          wx.request({
            url: `${this.globalData.apiBase}/user/login`,
            method: "POST",
            data: {
              code,
              nickname: profile.nickname,
              avatarUrl: profile.avatarUrl
            },
            success: (res) => {
              const body = res.data || {};
              if (body.code === 0) {
                this.setSession(body.data.token, body.data.user);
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
    }).then(
      (user) => {
        this.loginPromise = null;
        return user;
      },
      (err) => {
        this.loginPromise = null;
        throw err;
      }
    );
    return this.loginPromise;
  },

  getWeChatProfile() {
    return new Promise((resolve) => {
      if (!wx.getUserProfile) {
        resolve({});
        return;
      }
      wx.getUserProfile({
        desc: "用于完善会员资料",
        success: ({ userInfo }) => {
          resolve({
            nickname: userInfo.nickName,
            avatarUrl: userInfo.avatarUrl
          });
        },
        fail: () => resolve({})
      });
    });
  },

  fetchProfile() {
    const token = this.globalData.token || wx.getStorageSync("token");
    if (!token) {
      return Promise.reject(new Error("未登录"));
    }
    return new Promise((resolve, reject) => {
      wx.request({
        url: `${this.globalData.apiBase}/user/profile`,
        method: "GET",
        header: { Authorization: `Bearer ${token}` },
        success: (res) => {
          const body = res.data || {};
          if (body.code === 0) {
            this.setSession(token, body.data);
            resolve(body.data);
          } else {
            this.clearSession();
            reject(new Error(body.message || "登录已过期"));
          }
        },
        fail: reject
      });
    });
  },

  setSession(token, user) {
    this.globalData.token = token || "";
    this.globalData.user = user || null;
    if (token) {
      wx.setStorageSync("token", token);
    }
    if (user) {
      wx.setStorageSync("user", user);
    }
  },

  clearSession() {
    this.globalData.token = "";
    this.globalData.user = null;
    wx.removeStorageSync("token");
    wx.removeStorageSync("user");
  },

  logout() {
    this.clearSession();
    return Promise.resolve();
  }
});
