import request from './request'

export function getSysUserPage(params) {
  return request({ url: '/admin/sys/user/page', method: 'get', params })
}

export function getSysUserById(id) {
  return request({ url: `/admin/sys/user/${id}`, method: 'get' })
}

export function createSysUser(data) {
  return request({ url: '/admin/sys/user', method: 'post', data })
}

export function updateSysUser(data) {
  return request({ url: '/admin/sys/user', method: 'put', data })
}

export function deleteSysUser(id) {
  return request({ url: `/admin/sys/user/${id}`, method: 'delete' })
}

export function disableSysUser(id) {
  return request({ url: `/admin/sys/user/${id}/disable`, method: 'put' })
}

export function enableSysUser(id) {
  return request({ url: `/admin/sys/user/${id}/enable`, method: 'put' })
}
