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