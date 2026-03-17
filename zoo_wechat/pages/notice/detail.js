const { request } = require('../../utils/request')

Page({
  data: {
    id: '',
    notice: null,
  },

  onLoad(options) {
    const id = options && options.id
    this.setData({ id })
    this.loadNotice()
  },

  loadNotice() {
    const id = this.data.id
    if (!id) return Promise.resolve()

    // 用户端接口没有“详情”接口，这里用 active 列表兜底查找
    return request({
      url: '/user/show/notice/active',
      method: 'GET',
      data: { limit: -1 },
      showLoading: true,
      loadingText: '加载中',
    })
      .then((list) => {
        const arr = Array.isArray(list) ? list : []
        const found = arr.find((n) => String(n.id) === String(id))
        this.setData({ notice: found || null })
      })
      .catch((e) => {
        wx.showToast({ title: (e && e.msg) || e.message || '加载失败', icon: 'none' })
      })
  },
})

// pages/notice/detail.js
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