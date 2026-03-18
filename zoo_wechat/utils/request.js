const { getToken, clearAuth } = require('./storage')
const { ensureLogin } = require('./auth')

function getBaseUrl() {
  const app = getApp && getApp()
  return (app && app.globalData && app.globalData.baseUrl) || 'http://localhost:8080'
}

function normalizeUrl(path) {
  if (!path) return getBaseUrl()
  if (/^https?:\/\//.test(path)) return path
  const base = getBaseUrl().replace(/\/+$/, '')
  const p = String(path).replace(/^\/+/, '')
  return `${base}/${p}`
}

function request(options) {
  const {
    url,
    method = 'GET',
    data,
    header = {},
    timeout = 15000,
    showLoading = false,
    loadingText = '加载中',
    requireAuth = true,
  } = options || {}

  const runOnce = () =>
    new Promise((resolve, reject) => {
    if (showLoading) wx.showLoading({ title: loadingText, mask: true })

    const token = getToken()
    const finalHeader = Object.assign(
      { 'content-type': 'application/json' },
      token ? { authentication: token } : {},
      header
    )

    wx.request({
      url: normalizeUrl(url),
      method,
      data,
      header: finalHeader,
      timeout,
      success: (res) => {
        const { statusCode, data: body } = res || {}
        if (statusCode >= 200 && statusCode < 300) {
          if (body && typeof body.code !== 'undefined') {
            if (body.code === 1) return resolve(body.data)
            return reject({ type: 'biz', msg: body.msg || '请求失败', raw: body })
          }
          return resolve(body)
        }
        reject({ type: 'http', statusCode, msg: (body && body.msg) || '网络错误', raw: body })
      },
      fail: (err) => {
        const code = (err && (err.errno ?? err.errCode ?? err.errcode))
        let msg = (err && err.errMsg) || '网络请求失败'
        if (code === -102) {
          msg = '请求域名未配置合法域名(-102)，请见 app.js 注释或公众平台配置 request 合法域名'
        }
        reject({ type: 'network', msg, raw: err })
      },
      complete: () => {
        if (showLoading) wx.hideLoading()
      }
    })
    })

  if (!requireAuth) return runOnce()

  return ensureLogin()
    .then(() => runOnce())
    .catch((e) => {
      // 登录失败时直接抛出
      clearAuth()
      return Promise.reject(e)
    })
}

module.exports = {
  request,
}

