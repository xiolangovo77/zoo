const { request } = require('../../utils/request')

function formatDateYYYYMMDD(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

Page({
  data: {
    today: '',
    notices: [],
    schedules: [],
    loading: false,
  },

  onLoad() {
    const today = formatDateYYYYMMDD(new Date())
    this.setData({ today })
    this.refreshAll()
  },

  onPullDownRefresh() {
    this.refreshAll().finally(() => wx.stopPullDownRefresh())
  },

  refreshAll() {
    this.setData({ loading: true })
    return Promise.all([this.fetchNotices(), this.fetchSchedules()])
      .catch((e) => {
        wx.showToast({ title: (e && e.msg) || e.message || '加载失败', icon: 'none' })
      })
      .finally(() => this.setData({ loading: false }))
  },

  fetchNotices() {
    return request({
      url: '/user/show/notice/active',
      method: 'GET',
      data: { limit: 5 },
      showLoading: false,
    }).then((list) => this.setData({ notices: Array.isArray(list) ? list : [] }))
  },

  fetchSchedules() {
    return request({
      url: '/user/show/schedule',
      method: 'GET',
      data: { date: this.data.today },
      showLoading: false,
    }).then((list) => this.setData({ schedules: Array.isArray(list) ? list : [] }))
  },

  goNoticeList() {
    wx.navigateTo({ url: '/pages/notice/list' })
  },

  goNoticeDetail(e) {
    const id = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.id
    if (!id) return
    wx.navigateTo({ url: `/pages/notice/detail?id=${id}` })
  },

  goTicket() {
    wx.navigateTo({ url: '/pages/order/ticket' })
  },

  goMap() {
    wx.navigateTo({ url: '/pages/map/index' })
  },

  goRecognize() {
    wx.navigateTo({ url: '/pages/recognize/index' })
  },

  goChat() {
    wx.navigateTo({ url: '/pages/chat/index' })
  },
})
