const { uploadFile } = require('../../utils/upload')
const { request } = require('../../utils/request')

Page({
  data: {
    loading: false,
    localPath: '',
    imageUrl: '',
    resultTitle: '',
    resultText: '',
    resultNodes: '',
    navBarTotalPx: 88,
  },

  // 轻量 markdown 渲染（覆盖常见语法：标题、粗体、斜体、行内/块代码、列表、链接、换行）
  // 输出 HTML 字符串，交给 <rich-text> 渲染
  markdownToHtml(md) {
    const s = md === null || typeof md === 'undefined' ? '' : String(md)
    if (!s) return ''

    const escapeHtml = (str) =>
      String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;')

    // 先整体转义，避免注入；后续仅插入我们生成的标签
    let text = escapeHtml(s).replace(/\r\n/g, '\n')

    // 代码块：```lang?\n...\n```
    text = text.replace(/```[^\n]*\n([\s\S]*?)\n```/g, (_m, code) => {
      return `<pre class="md-pre"><code class="md-code">${code}</code></pre>`
    })

    // 分段处理（保留 code block 生成的 html）
    const blocks = text.split(/\n{2,}/)
    const htmlBlocks = blocks.map((rawBlock) => {
      const block = rawBlock.trim()
      if (!block) return ''
      if (block.startsWith('<pre')) return block

      // 标题
      const heading = block.match(/^(#{1,6})\s+(.+)$/)
      if (heading) {
        const level = heading[1].length
        const content = this.inlineMdToHtml(heading[2])
        return `<h${level} class="md-h md-h${level}">${content}</h${level}>`
      }

      // 无序列表（简单：同一块里多行以 -/* 开头）
      const lines = block.split('\n')
      const isUl = lines.every((l) => /^\s*[-*]\s+/.test(l))
      if (isUl) {
        const items = lines
          .map((l) => l.replace(/^\s*[-*]\s+/, ''))
          .map((item) => `<li class="md-li">${this.inlineMdToHtml(item)}</li>`)
          .join('')
        return `<ul class="md-ul">${items}</ul>`
      }

      // 普通段落（单换行变 <br/>）
      const content = this.inlineMdToHtml(block).replace(/\n/g, '<br/>')
      return `<p class="md-p">${content}</p>`
    })

    return htmlBlocks.filter(Boolean).join('')
  },

  inlineMdToHtml(text) {
    let s = String(text || '')

    // 链接 [text](url)
    s = s.replace(/\[([^\]]+)\]\(([^)]+)\)/g, (_m, label, url) => {
      // url 已被 escape 过，这里只做最基础的协议限制，避免 javascript:
      const safeUrl = String(url).trim()
      if (!/^https?:\/\//i.test(safeUrl)) return label
      return `<a class="md-a" href="${safeUrl}">${label}</a>`
    })

    // 行内代码 `code`
    s = s.replace(/`([^`]+)`/g, (_m, code) => `<code class="md-inline-code">${code}</code>`)

    // 粗体 **text** / __text__
    s = s.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    s = s.replace(/__([^_]+)__/g, '<strong>$1</strong>')

    // 斜体 *text* / _text_（避免与粗体冲突，放在粗体后）
    s = s.replace(/(^|[^*])\*([^*\n]+)\*([^*]|$)/g, '$1<em>$2</em>$3')
    s = s.replace(/(^|[^_])_([^_\n]+)_([^_]|$)/g, '$1<em>$2</em>$3')

    return s
  },

  onReady() {
    try {
      const sys = wx.getWindowInfo ? wx.getWindowInfo() : wx.getSystemInfoSync()
      const dev = wx.getDeviceInfo ? wx.getDeviceInfo() : sys
      const platform = (dev && dev.platform) || sys.platform
      const statusBar = sys.statusBarHeight || 20
      // 小程序顶部导航栏（状态栏 + 自定义菜单按钮高度）估算
      const bar = platform === 'android' ? 48 : 44
      this.setData({ navBarTotalPx: statusBar + bar })
    } catch (e) {
      this.setData({ navBarTotalPx: 88 })
    }
  },

  onChoose() {
    if (this.data.loading) return
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sourceType: ['camera', 'album'],
      sizeType: ['compressed'],
      success: (res) => {
        const file = res && res.tempFiles && res.tempFiles[0]
        const path = file && file.tempFilePath
        if (!path) return
        this.setData({ localPath: path, imageUrl: '', resultTitle: '', resultText: '' })
      },
      fail: () => {},
    })
  },

  onRecognize() {
    if (this.data.loading) return
    if (!this.data.localPath) {
      wx.showToast({ title: '请先选择图片', icon: 'none' })
      return
    }
    this.uploadAndRecognize(this.data.localPath)
  },

  uploadAndRecognize(filePath) {
    this.setData({ loading: true })

    uploadFile({
      url: '/user/common/upload',
      filePath,
      name: 'file',
    })
      .then((uploadRes) => {
        // 兼容多种后端返回：string / { url } / { imageUrl } / { data: { url } } 等
        const pick = (v) => (v === null || typeof v === 'undefined' ? '' : String(v))
        const imageUrl =
          pick(uploadRes) ||
          pick(uploadRes && uploadRes.url) ||
          pick(uploadRes && uploadRes.imageUrl) ||
          pick(uploadRes && uploadRes.path) ||
          pick(uploadRes && uploadRes.fileUrl) ||
          pick(uploadRes && uploadRes.filePath) ||
          pick(uploadRes && uploadRes.data && (uploadRes.data.url || uploadRes.data.imageUrl))

        if (!imageUrl) {
          const detail = (() => {
            try {
              return JSON.stringify(uploadRes)
            } catch (_) {
              return String(uploadRes)
            }
          })()
          throw new Error(`上传未返回 imageUrl：${detail}`)
        }
        this.setData({ imageUrl })
        return request({
          url: '/user/common/recognize',
          method: 'GET',
          data: { imageUrl: String(imageUrl) },
          showLoading: false,
        })
      })
      .then((text) => {
        const resultText = String(text || '')
        this.setData({
          resultTitle: '识别结果',
          resultText,
          resultNodes: this.markdownToHtml(resultText),
        })
      })
      .catch((e) => {
        wx.showToast({ title: (e && e.msg) || e.message || '识别失败', icon: 'none' })
      })
      .finally(() => {
        this.setData({ loading: false })
      })
  },

  onClear() {
    this.setData({ localPath: '', imageUrl: '', resultTitle: '', resultText: '', resultNodes: '' })
  },

  goHome() {
    wx.reLaunch({ url: '/pages/index/index' })
  },
  goChat() {
    wx.reLaunch({ url: '/pages/chat/index' })
  },
})