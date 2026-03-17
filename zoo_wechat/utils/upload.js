const { ensureLogin } = require('./auth')
const { getToken } = require('./storage')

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

function uploadFile({ url, filePath, name = 'file', formData = {}, timeout = 30000 }) {
  return ensureLogin().then(() => {
    const token = getToken()
    return new Promise((resolve, reject) => {
      wx.uploadFile({
        url: normalizeUrl(url),
        filePath,
        name,
        formData,
        timeout,
        header: token ? { authentication: token } : {},
        success: (res) => {
          let body = res && res.data
          try {
            body = typeof body === 'string' ? JSON.parse(body) : body
          } catch (_) {
            // ignore
          }
          if (body && typeof body.code !== 'undefined') {
            // 与 request.js 保持一致：常见后端约定 code=1 表示成功；也兼容 code=0
            const code = Number(body.code)
            if (code === 1 || code === 0) return resolve(body.data)
            return reject({ type: 'biz', msg: body.msg || '上传失败', raw: body })
          }
          resolve(body)
        },
        fail: (err) => reject({ type: 'network', msg: (err && err.errMsg) || '上传失败', raw: err }),
      })
    })
  })
}

module.exports = {
  uploadFile,
}

