// index.js
Page({
  data: {
    loginCode: '',
    loginError: ''
  },

  onGetLoginCode() {
    this.setData({ loginCode: '', loginError: '' })
    wx.login({
      success: (res) => {
        if (res && res.code) {
          this.setData({ loginCode: res.code })
        } else {
          this.setData({ loginError: 'wx.login 未返回 code' })
        }
      },
      fail: (err) => {
        this.setData({ loginError: (err && err.errMsg) || 'wx.login 失败' })
      }
    })
  },

  onCopyLoginCode() {
    const code = this.data.loginCode
    if (!code) {
      wx.showToast({ title: '暂无 code', icon: 'none' })
      return
    }
    wx.setClipboardData({ data: code })
  }
})
