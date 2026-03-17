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
        this.uploadAndRecognize(path)
      },
      fail: () => {},
    })
  },

  uploadAndRecognize(filePath) {
    this.setData({ loading: true })
    wx.showLoading({ title: '识别中', mask: true })

    uploadFile({
      url: '/admin/common/upload',
      filePath,
      name: 'file',
    })
      .then((imageUrl) => {
        if (!imageUrl) throw new Error('上传未返回 imageUrl')
        this.setData({ imageUrl: String(imageUrl) })
        return request({
          url: '/admin/common/recognize',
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
        wx.hideLoading()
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

// pages/recognize/index.js
Page({

  /**
   * 页面的初始数据
   */
  data: {

  },

  /**
   * 生命周期函数--监听页面加载
   */
  onLoad(options) {

  },

  /**
   * 生命周期函数--监听页面初次渲染完成
   */
  onReady() {

  },

  /**
   * 生命周期函数--监听页面显示
   */
  onShow() {

  },

  /**
   * 生命周期函数--监听页面隐藏
   */
  onHide() {

  },

  /**
   * 生命周期函数--监听页面卸载
   */
  onUnload() {

  },

  /**
   * 页面相关事件处理函数--监听用户下拉动作
   */
  onPullDownRefresh() {

  },

  /**
   * 页面上拉触底事件的处理函数
   */
  onReachBottom() {

  },

  /**
   * 用户点击右上角分享
   */
  onShareAppMessage() {

  }
})