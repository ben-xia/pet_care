const app = getApp()

function token() {
  return wx.getStorageSync("token")
}

function request(path, options = {}) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: `${app.globalData.apiBaseUrl}${path}`,
      method: options.method || "GET",
      data: options.data || {},
      header: {
        "Content-Type": "application/json",
        "Authorization": token() ? `Bearer ${token()}` : ""
      },
      success(res) {
        if (res.statusCode >= 200 && res.statusCode < 300 && res.data && res.data.success) {
          resolve(res.data.data)
        } else {
          const message = res.data && res.data.message ? res.data.message : "请求失败"
          reject(new Error(message))
        }
      },
      fail(err) {
        reject(new Error(err.errMsg || "网络异常"))
      }
    })
  })
}

function login() {
  return new Promise((resolve, reject) => {
    wx.login({
      success(res) {
        request("/api/mp/auth/login", {
          method: "POST",
          data: { code: res.code || `dev-${Date.now()}` }
        }).then(data => {
          wx.setStorageSync("token", data.token)
          resolve(data)
        }).catch(reject)
      },
      fail: reject
    })
  })
}

function authedRequest(path, options) {
  if (token()) {
    return request(path, options)
  }
  return login().then(() => request(path, options))
}

module.exports = {
  request,
  authedRequest,
  login
}
