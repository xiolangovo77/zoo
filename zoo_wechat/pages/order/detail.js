const { request } = require('../../utils/request')

Page({
  data: {
    orderNo: '',
    order: null,
    paying: false,
    canceling: false,
  },

  onLoad(options) {
    const orderNo = options && options.orderNo
    this.setData({ orderNo })
    this.loadDetail()
  },

  loadDetail() {
    const orderNo = this.data.orderNo
    if (!orderNo) return Promise.resolve()
    return request({
      url: '/user/order/detail',
      method: 'GET',
      data: { orderNo },
      showLoading: true,
      loadingText: '加载中',
    })
      .then((vo) => this.setData({ order: vo || null }))
      .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '加载失败', icon: 'none' }))
  },

  onPay() {
    if (this.data.paying) return
    const orderNo = this.data.orderNo
    this.setData({ paying: true })
    request({
      url: '/user/order/pay',
      method: 'POST',
      data: { orderNo },
      showLoading: true,
      loadingText: '支付中',
    })
      .then(() => {
        wx.showToast({ title: '支付成功', icon: 'success' })
        return this.loadDetail()
      })
      .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '支付失败', icon: 'none' }))
      .finally(() => this.setData({ paying: false }))
  },

  onCancel() {
    if (this.data.canceling) return
    const orderNo = this.data.orderNo
    wx.showModal({
      title: '取消订单',
      content: '确认取消该订单吗？',
      confirmText: '取消订单',
      success: (res) => {
        if (!res || !res.confirm) return
        this.setData({ canceling: true })
        request({
          url: '/user/order/cancel',
          method: 'POST',
          data: { orderNo },
          showLoading: true,
          loadingText: '处理中',
        })
          .then(() => {
            wx.showToast({ title: '已取消', icon: 'success' })
            return this.loadDetail()
          })
          .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '取消失败', icon: 'none' }))
          .finally(() => this.setData({ canceling: false }))
      },
    })
  },

  statusText(status) {
    const map = {
      0: '待支付',
      1: '已支付',
      2: '已部分入园',
      3: '已全部入园',
      4: '已退款',
      5: '已取消',
    }
    return map[status] || '未知'
  },

  ticketTypeText(t) {
    const map = { 1: '成人票', 2: '儿童票', 3: '优待票' }
    return map[t] || `票种${t}`
  },
})

// pages/order/detail.js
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