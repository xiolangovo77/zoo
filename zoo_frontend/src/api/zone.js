import request from './request'

export function getZoneList() {
  return request({ url: '/admin/zoozone/list', method: 'get' })
}

export function getZonePage(params) {
  return request({ url: '/admin/zoozone/page', method: 'get', params })
}

export function getZoneById(id) {
  return request({ url: `/admin/zoozone/${id}`, method: 'get' })
}

export function createZone(data) {
  return request({ url: '/admin/zoozone', method: 'post', data })
}

export function updateZone(data) {
  return request({ url: '/admin/zoozone', method: 'put', data })
}

export function deleteZone(id) {
  return request({ url: `/admin/zoozone/${id}`, method: 'delete' })
}
