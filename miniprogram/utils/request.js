const app = getApp();

function request(path, options = {}) {
  const token = app.globalData.token || wx.getStorageSync("token");
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${app.globalData.apiBase}${path}`,
      method: options.method || "GET",
      data: options.data || {},
      header: {
        "content-type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {})
      },
      success: (res) => {
        const body = res.data || {};
        if (body.code === 0) {
          resolve(body.data);
        } else if (body.code === 401) {
          wx.removeStorageSync("token");
          app.globalData.token = "";
          wx.showToast({ title: body.message || "请先登录", icon: "none" });
          reject(body);
        } else {
          wx.showToast({ title: body.message || "请求失败", icon: "none" });
          reject(body);
        }
      },
      fail: (err) => {
        wx.showToast({ title: "网络异常", icon: "none" });
        reject(err);
      }
    });
  });
}

module.exports = { request };
