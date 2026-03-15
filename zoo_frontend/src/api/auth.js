import request from './request'

export function login(data) {
  return request({
    url: '/admin/sys/user/login',
    method: 'post',
    data,
  })
}

export function logout() {
  return request({
    url: '/admin/sys/user/loginout',
    method: 'post',
  })
}
