const { request } = require('../../utils/request')

function formatDateYYYYMMDD(d) {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function formatTimeHHmm(t) {
  if (!t) return ''
  if (typeof t === 'string') return t
  const hour = t.hour
  const minute = t.minute
  if (typeof hour === 'number' && typeof minute === 'number') {
    return `${String(hour).padStart(2, '0')}:${String(minute).padStart(2, '0')}`
  }
  return ''
}

Page({
  data: {
    today: '',
    notices: [],
    schedules: [],
    loading: false,
    noticeCurrent: 0,
  },

  onLoad() {
    const today = formatDateYYYYMMDD(new Date())
    this.setData({ today })
    this.refreshAll()
  },

  onNoticeSwiperChange(e) {
    const current = e.detail && e.detail.current
    if (typeof current === 'number') this.setData({ noticeCurrent: current })
  },

  onNoticeDotTap(e) {
    const index = e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.index
    const n = typeof index === 'number' ? index : parseInt(index, 10)
    if (!isNaN(n)) this.setData({ noticeCurrent: n })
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
    }).then((list) => {
      const notices = Array.isArray(list) ? list : []
      this.setData({ notices, noticeCurrent: 0 })
    })
  },

  fetchSchedules() {
    return request({
      url: '/user/show/schedule',
      method: 'GET',
      data: { date: this.data.today },
      showLoading: false,
    }).then((list) => {
      const schedules = (Array.isArray(list) ? list : []).map((it) => {
        const start = formatTimeHHmm(it && it.startTime)
        const end = formatTimeHHmm(it && it.endTime)
        return Object.assign({}, it, {
          startTimeText: start || '—',
          endTimeText: end || '—',
        })
      })
      this.setData({ schedules })
    })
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
