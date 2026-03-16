import request from './request'

// 演出日程管理
export function getShowSchedulePage(params) {
  return request({ url: '/admin/show/schedule/page', method: 'get', params })
}

export function getShowScheduleById(id) {
  return request({ url: `/admin/show/schedule/${id}`, method: 'get' })
}

export function createShowSchedule(data) {
  return request({ url: '/admin/show/schedule', method: 'post', data })
}

export function updateShowSchedule(data) {
  return request({ url: '/admin/show/schedule', method: 'put', data })
}

export function deleteShowSchedule(id) {
  return request({ url: `/admin/show/schedule/${id}`, method: 'delete' })
}

// 通知管理
export function getShowNoticePage(params) {
  return request({ url: '/admin/show/notice/page', method: 'get', params })
}

export function getShowNoticeById(id) {
  return request({ url: `/admin/show/notice/${id}`, method: 'get' })
}

export function createShowNotice(data) {
  return request({ url: '/admin/show/notice', method: 'post', data })
}

export function updateShowNotice(data) {
  return request({ url: '/admin/show/notice', method: 'put', data })
}

export function deleteShowNotice(id) {
  return request({ url: `/admin/show/notice/${id}`, method: 'delete' })
}

