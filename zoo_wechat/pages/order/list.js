const { request } = require('../../utils/request')

Page({
  data: {
    page: 1,
    pageSize: 10,
    orders: [],
    loadingMore: false,
    noMore: false,
  },

  onLoad() {
    this.refresh()
  },

  onPullDownRefresh() {
    this.refresh().finally(() => wx.stopPullDownRefresh())
  },

  refresh() {
    this.setData({ page: 1, orders: [], noMore: false })
    return this.loadMore()
  },

  loadMore() {
    if (this.data.loadingMore || this.data.noMore) return Promise.resolve()
    this.setData({ loadingMore: true })

    const { page, pageSize } = this.data
    return request({
      url: '/user/order/list',
      method: 'GET',
      data: { page, pageSize },
      showLoading: false,
    })
      .then((pageResult) => {
        const total = pageResult && pageResult.total
        const records = (pageResult && pageResult.records) || []
        const nextList = this.data.orders.concat(Array.isArray(records) ? records : [])
        const noMore = typeof total === 'number' ? nextList.length >= total : records.length < pageSize
        this.setData({ orders: nextList, page: page + 1, noMore })
      })
      .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '加载失败', icon: 'none' }))
      .finally(() => this.setData({ loadingMore: false }))
  },

  goDetail(e) {
    const orderNo = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.orderno
    if (!orderNo) return
    wx.navigateTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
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
})

// pages/order/list.js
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