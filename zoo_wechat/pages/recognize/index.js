const { uploadFile } = require('../../utils/upload')
const { request } = require('../../utils/request')

Page({
  data: {
    loading: false,
    localPath: '',
    imageUrl: '',
    resultTitle: '',
    resultText: '',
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
        this.setData({
          resultTitle: '识别结果',
          resultText: String(text || ''),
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
    this.setData({ localPath: '', imageUrl: '', resultTitle: '', resultText: '' })
  },

  goHome() {
    wx.navigateTo({ url: '/pages/index/index' })
  },
  goChat() {
    wx.navigateTo({ url: '/pages/chat/index' })
  },
})