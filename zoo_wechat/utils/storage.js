const TOKEN_KEY = 'ZOO_TOKEN'
const USER_ID_KEY = 'ZOO_USER_ID'

function setToken(token) {
  wx.setStorageSync(TOKEN_KEY, token || '')
}

function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || ''
}

function setUserId(userId) {
  wx.setStorageSync(USER_ID_KEY, userId || '')
}

function getUserId() {
  return wx.getStorageSync(USER_ID_KEY) || ''
}

function clearAuth() {
  wx.removeStorageSync(TOKEN_KEY)
  wx.removeStorageSync(USER_ID_KEY)
}

module.exports = {
  TOKEN_KEY,
  USER_ID_KEY,
  setToken,
  getToken,
  setUserId,
  getUserId,
  clearAuth,
}

