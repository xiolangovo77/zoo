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
      url: '/user/order/detail?orderNo=' + encodeURIComponent(orderNo),
      method: 'GET',
      data: {},
      showLoading: true,
      loadingText: '加载中',
    })
      .then((vo) => {
        const order = vo
          ? {
              ...vo,
              status: typeof vo.status === 'undefined' || vo.status === null ? vo.status : Number(vo.status),
              statusLabel: getStatusLabel(vo.status),
            }
          : null
        this.setData({ order })
      })
      .catch((e) => wx.showToast({ title: (e && e.msg) || e.message || '加载失败', icon: 'none' }))
  },

  onPay() {
    if (this.data.paying) return
    const orderNo = this.data.orderNo
    this.setData({ paying: true })
    request({
      url: '/user/order/pay?orderNo=' + encodeURIComponent(orderNo),
      method: 'POST',
      data: {},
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
          url: '/user/order/cancel?orderNo=' + encodeURIComponent(orderNo),
          method: 'POST',
          data: {},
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

  statusText: getStatusLabel,

  ticketTypeText(t) {
    const map = { 1: '成人票', 2: '儿童票', 3: '优待票' }
    return map[t] || `票种${t}`
  },
})