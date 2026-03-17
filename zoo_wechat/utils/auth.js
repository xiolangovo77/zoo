const { getToken, setToken, getUserId, setUserId, clearAuth } = require('./storage')

let inFlight = null

function getBaseUrl() {
  const app = typeof getApp === 'function' && getApp()
  return (app && app.globalData && app.globalData.baseUrl) || 'http://localhost:8080'
}

function loginRequest(code) {
  const base = getBaseUrl().replace(/\/+$/, '')
  const url = `${base}/user/user/login`
  return new Promise((resolve, reject) => {
    wx.request({
      url,
      method: 'POST',
      data: { code },
      header: { 'content-type': 'application/json' },
      success: (res) => {
        const body = res && res.data
        if (res.statusCode >= 200 && res.statusCode < 300 && body && body.code === 1) {
          resolve(body.data)
        } else {
          reject({ msg: (body && body.msg) || '登录失败', raw: body })
        }
      },
      fail: (err) => reject({ msg: (err && err.errMsg) || '网络错误', raw: err }),
    })
  })
}

function ensureLogin() {
  const token = getToken()
  const userId = getUserId()
  if (token && userId) return Promise.resolve({ token, userId })
  if (inFlight) return inFlight

  inFlight = new Promise((resolve, reject) => {
    wx.login({
      success: (res) => {
        const code = res && res.code
        if (!code) {
          inFlight = null
          reject(new Error('wx.login 未返回 code'))
          return
        }
        loginRequest(code)
          .then((loginVo) => {
            const nextToken = loginVo && loginVo.token
            const nextUserId = loginVo && loginVo.id
            if (!nextToken || !nextUserId) throw new Error('登录返回缺少 token 或 id')
            setToken(nextToken)
            setUserId(String(nextUserId))
            resolve({ token: nextToken, userId: String(nextUserId) })
          })
          .catch((e) => {
            clearAuth()
            reject(e)
          })
          .finally(() => {
            inFlight = null
          })
      },
      fail: (err) => {
        inFlight = null
        reject(err)
      }
    })
  })

  return inFlight
}

module.exports = {
  ensureLogin,
}

