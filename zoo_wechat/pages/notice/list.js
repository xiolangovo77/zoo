const { request } = require('../../utils/request')

Page({
  data: {
    notices: [],
    loading: false,
  },

  onLoad() {
    this.refresh()
  },

  onPullDownRefresh() {
    this.refresh().finally(() => wx.stopPullDownRefresh())
  },

  refresh() {
    this.setData({ loading: true })
    return request({
      url: '/user/show/notice/active',
      method: 'GET',
      data: { limit: -1 },
      showLoading: false,
    })
      .then((list) => this.setData({ notices: Array.isArray(list) ? list : [] }))
      .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '加载失败', icon: 'none' }))
      .finally(() => this.setData({ loading: false }))
  },

  goDetail(e) {
    const id = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.id
    if (!id) return
    wx.navigateTo({ url: `/pages/notice/detail?id=${id}` })
  },
})