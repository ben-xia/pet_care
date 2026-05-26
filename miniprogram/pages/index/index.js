const api = require("../../utils/api")

Page({
  data: {
    packages: [],
    selectedPackageIndex: 0,
    petTypes: ["小型犬", "中大型犬", "猫咪"],
    petTypeIndex: 0,
    timeSlots: ["10:00-12:00", "13:00-15:00", "15:00-17:00", "18:00-20:30"],
    timeSlotIndex: 0,
    form: {
      ownerName: "",
      phone: "",
      bookingDate: "",
      note: ""
    }
  },

  onLoad() {
    this.loadPackages()
  },

  loadPackages() {
    api.request("/api/mp/service-packages").then(packages => {
      this.setData({ packages })
    }).catch(err => {
      wx.showToast({ title: err.message, icon: "none" })
    })
  },

  onPackageChange(e) {
    const value = e.detail && e.detail.value !== undefined ? e.detail.value : e.currentTarget.dataset.index
    this.setData({ selectedPackageIndex: Number(value) })
  },

  onPetTypeChange(e) {
    this.setData({ petTypeIndex: Number(e.detail.value) })
  },

  onTimeSlotChange(e) {
    this.setData({ timeSlotIndex: Number(e.detail.value) })
  },

  onDateChange(e) {
    this.setData({ "form.bookingDate": e.detail.value })
  },

  onInput(e) {
    this.setData({ [`form.${e.currentTarget.dataset.field}`]: e.detail.value })
  },

  callShop() {
    wx.makePhoneCall({ phoneNumber: "13800008888" })
  },

  submitBooking() {
    const pkg = this.data.packages[this.data.selectedPackageIndex]
    if (!pkg) {
      wx.showToast({ title: "请先选择套餐", icon: "none" })
      return
    }
    const payload = {
      servicePackageId: pkg.id,
      ownerName: this.data.form.ownerName,
      phone: this.data.form.phone,
      petType: this.data.petTypes[this.data.petTypeIndex],
      bookingDate: this.data.form.bookingDate,
      timeSlot: this.data.timeSlots[this.data.timeSlotIndex],
      note: this.data.form.note
    }
    api.authedRequest("/api/mp/bookings", { method: "POST", data: payload })
      .then(booking => api.authedRequest(`/api/mp/bookings/${booking.id}/pay`, { method: "POST" })
        .then(pay => {
          if (pay.payParams) {
            wx.requestPayment({
              ...pay.payParams,
              success: () => this.paySuccess(),
              fail: () => wx.showToast({ title: "支付未完成，可在我的预约继续处理", icon: "none" })
            })
          } else {
            wx.showToast({ title: "预约已创建", icon: "success" })
            wx.switchTab({ url: "/pages/bookings/bookings" })
          }
        }))
      .catch(err => wx.showToast({ title: err.message, icon: "none" }))
  },

  paySuccess() {
    wx.showToast({ title: "支付成功", icon: "success" })
    wx.switchTab({ url: "/pages/bookings/bookings" })
  }
})
