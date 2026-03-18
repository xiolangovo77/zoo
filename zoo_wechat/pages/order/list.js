const { request } = require('../../utils/request')

function getStatusLabel(status) {
  const s = Number(status)
  const map = {
    0: '待支付',
    1: '已支付',
    2: '已部分入园',
    3: '已全部入园',
    4: '已退款',
    5: '已取消',
  }
  return Number.isNaN(s) ? '未知' : map[s] || '未知'
}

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
        const normalized = (Array.isArray(records) ? records : []).map((it) => ({
          ...it,
          status: typeof it?.status === 'undefined' || it?.status === null ? it?.status : Number(it.status),
          statusLabel: getStatusLabel(it?.status),
        }))
        const nextList = this.data.orders.concat(normalized)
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

  goTicket() {
    wx.redirectTo({ url: '/pages/order/ticket' })
  },

  onScrollToLower() {
    this.loadMore()
  },

  statusText: getStatusLabel,
})