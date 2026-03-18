const { request } = require('../../utils/request')
const { ensureLogin } = require('../../utils/auth')
const { getUserId } = require('../../utils/storage')

function uid() {
  return `${Date.now()}_${Math.random().toString(16).slice(2)}`
}

Page({
  data: {
    input: '',
    messages: [
      { id: uid(), role: 'ai', text: '你好！我是你的专属 AI 导游。我已学习了园区最新的动态和规则，有什么可以帮你的吗？' }
    ],
    sending: false,
    scrollIntoView: '',
    listPaddingBottom: 0,
    /** Skyline + 键盘：关闭 adjust-position 后用手动抬高输入区 */
    keyboardHeight: 0,
    bottomAreaBottomPx: 72,
    navBarTotalPx: 88,
  },

  onLoad() {
    this._keyboardListener = (res) => {
      const h = Math.ceil((res && res.height) || 0)
      if (h === (this.data.keyboardHeight || 0)) return
      this.setData({ keyboardHeight: h }, () => this.updateBottomInset())
    }
    if (typeof wx !== 'undefined' && wx.onKeyboardHeightChange) {
      wx.onKeyboardHeightChange(this._keyboardListener)
    }
  },

  onUnload() {
    if (this._keyboardListener && typeof wx !== 'undefined' && wx.offKeyboardHeightChange) {
      wx.offKeyboardHeightChange(this._keyboardListener)
    }
  },

  onShow() {
    ensureLogin().catch(() => {})
    this.updateBottomInset()
    this.scrollToBottom()
  },

  onReady() {
    try {
      const sys = wx.getWindowInfo ? wx.getWindowInfo() : wx.getSystemInfoSync()
      const dev = wx.getDeviceInfo ? wx.getDeviceInfo() : sys
      const platform = (dev && dev.platform) || sys.platform
      const statusBar = sys.statusBarHeight || 20
      const bar = platform === 'android' ? 48 : 44
      this.setData({ navBarTotalPx: statusBar + bar })
    } catch (e) {
      this.setData({ navBarTotalPx: 88 })
    }
    this.updateBottomInset()
  },

  onInput(e) {
    this.setData({ input: (e && e.detail && e.detail.value) || '' })
  },

  onQuick(e) {
    const text = e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.text
    if (!text) return
    this.setData({ input: text })
    this.onSend()
  },

  append(role, text) {
    const msgId = uid()
    const next = (this.data.messages || []).concat([{ id: msgId, role, text }])
    this.setData({ messages: next }, () => this.scrollToBottom())
  },

  scrollToBottom() {
    // 通过两次 setData 触发 scroll-into-view，即使目标 id 不变也能滚动
    this.setData({ scrollIntoView: '' }, () => {
      if (typeof wx !== 'undefined' && wx.nextTick) {
        wx.nextTick(() => this.setData({ scrollIntoView: 'chat-bottom' }))
      } else {
        this.setData({ scrollIntoView: 'chat-bottom' })
      }
    })
  },

  updateBottomInset() {
    const q = wx.createSelectorQuery().in(this)
    q.select('.bottom-area').boundingClientRect()
    q.select('.bottom-nav').boundingClientRect()
    q.exec((res) => {
      const bottomAreaRect = res && res[0]
      const bottomNavRect = res && res[1]
      const bottomNavH = Math.ceil((bottomNavRect && bottomNavRect.height) || 56)
      const bottomAreaH = Math.ceil((bottomAreaRect && bottomAreaRect.height) || 72)
      const kb = this.data.keyboardHeight || 0
      // 键盘弹出时底部 Tab 被键盘盖住，不能再 + bottomNavH，否则会多出一大块空白
      const bottomPx = kb > 0 ? kb : bottomNavH
      const pad =
        kb > 0 ? bottomAreaH + kb + 16 : bottomAreaH + bottomNavH + 16
      this.setData(
        {
          bottomAreaBottomPx: bottomPx,
          listPaddingBottom: pad,
        },
        () => {
          if (kb > 0) this.scrollToBottom()
        }
      )
    })
  },

  onSend() {
    const message = (this.data.input || '').trim()
    if (!message || this.data.sending) return

    this.append('user', message)
    this.setData({ input: '', sending: true })

    const userId = getUserId()
    request({
      url: '/ai/chat',
      method: 'GET',
      data: { userId, message },
      showLoading: false,
      requireAuth: true,
    })
      .then((answer) => {
        this.append('ai', String(answer || ''))
      })
      .catch((e) => {
        this.append('ai', `我遇到了一点问题：${(e && e.msg) || e.message || '请求失败'}`)
      })
      .finally(() => this.setData({ sending: false }))
  },

  goHome() {
    wx.navigateTo({ url: '/pages/index/index' })
  },
  goRecognize() {
    wx.navigateTo({ url: '/pages/recognize/index' })
  },
})

