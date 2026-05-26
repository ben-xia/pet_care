const api = require("../../utils/api")

Page({
  data: {
    bookings: []
  },

  onShow() {
    this.load()
  },

  load() {
    api.authedRequest("/api/mp/bookings").then(bookings => {
      this.setData({ bookings })
    }).catch(err => wx.showToast({ title: err.message, icon: "none" }))
  },

  cancel(e) {
    const id = e.currentTarget.dataset.id
    api.authedRequest(`/api/mp/bookings/${id}/cancel`, { method: "PATCH" }).then(() => {
      wx.showToast({ title: "已取消", icon: "success" })
      this.load()
    }).catch(err => wx.showToast({ title: err.message, icon: "none" }))
  },

  pay(e) {
    const id = e.currentTarget.dataset.id
    api.authedRequest(`/api/mp/bookings/${id}/pay`, { method: "POST" }).then(pay => {
      if (!pay.payParams) {
        wx.showToast({ title: "支付单已创建", icon: "none" })
        return
      }
      wx.requestPayment({
        ...pay.payParams,
        success: () => this.load(),
        fail: () => wx.showToast({ title: "支付未完成", icon: "none" })
      })
    }).catch(err => wx.showToast({ title: err.message, icon: "none" }))
  }
})
