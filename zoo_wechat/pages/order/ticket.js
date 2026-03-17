const { request } = require('../../utils/request')

function formatDateYYYYMMDD(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

Page({
  data: {
    loading: false,
    visitDate: '',
    prices: {
      adult: 80,
      child: 40,
      special: 60,
    },
    qty: {
      adult: 1,
      child: 0,
      special: 0,
    },
    totalAmount: 80,
  },

  onLoad() {
    const today = formatDateYYYYMMDD(new Date())
    this.setData({ visitDate: today })
    this.recalc()
  },

  onDate(e) {
    const v = e && e.detail && e.detail.value
    if (!v) return
    this.setData({ visitDate: v })
  },

  inc(e) {
    const key = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.key
    if (!key) return
    const qty = Object.assign({}, this.data.qty)
    qty[key] = (qty[key] || 0) + 1
    this.setData({ qty })
    this.recalc()
  },

  dec(e) {
    const key = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.key
    if (!key) return
    const qty = Object.assign({}, this.data.qty)
    qty[key] = Math.max(0, (qty[key] || 0) - 1)
    this.setData({ qty })
    this.recalc()
  },

  recalc() {
    const { prices, qty } = this.data
    const total =
      (prices.adult || 0) * (qty.adult || 0) +
      (prices.child || 0) * (qty.child || 0) +
      (prices.special || 0) * (qty.special || 0)
    this.setData({ totalAmount: Number(total.toFixed(2)) })
  },

  onSubmit() {
    if (this.data.loading) return
    const { visitDate, prices, qty, totalAmount } = this.data
    if (!visitDate) return
    if (totalAmount <= 0) {
      wx.showToast({ title: '请选择票数', icon: 'none' })
      return
    }

    const details = []
    if (qty.adult > 0) details.push({ ticketType: 1, unitPrice: prices.adult, quantity: qty.adult })
    if (qty.child > 0) details.push({ ticketType: 2, unitPrice: prices.child, quantity: qty.child })
    if (qty.special > 0) details.push({ ticketType: 3, unitPrice: prices.special, quantity: qty.special })

    this.setData({ loading: true })
    request({
      url: '/user/order/submit',
      method: 'POST',
      data: { visitDate, totalAmount, details },
      showLoading: true,
      loadingText: '提交中',
    })
      .then((vo) => {
        const orderNo = vo && vo.orderNo
        if (!orderNo) throw new Error('下单未返回 orderNo')
        wx.showModal({
          title: '提交成功',
          content: '是否立即支付？',
          confirmText: '支付',
          cancelText: '稍后',
          success: (res) => {
            if (!res || !res.confirm) {
              wx.navigateTo({ url: '/pages/order/list' })
              return
            }
            this.pay(orderNo)
          },
        })
      })
      .catch((e) => {
        wx.showToast({ title: (e && e.msg) || e.message || '下单失败', icon: 'none' })
      })
      .finally(() => this.setData({ loading: false }))
  },

  pay(orderNo) {
    wx.showLoading({ title: '支付中', mask: true })
    request({
      url: '/user/order/pay',
      method: 'POST',
      data: { orderNo },
      showLoading: false,
    })
      .then(() => {
        wx.showToast({ title: '支付成功', icon: 'success' })
        setTimeout(() => wx.navigateTo({ url: `/pages/order/detail?orderNo=${orderNo}` }), 600)
      })
      .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '支付失败', icon: 'none' }))
      .finally(() => wx.hideLoading())
  },

  goOrders() {
    wx.navigateTo({ url: '/pages/order/list' })
  },
})

// pages/order/ticket.js
Page({

  /**
   * 页面的初始数据
   */
  data: {

  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {

  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {

  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {

  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {

  }
})