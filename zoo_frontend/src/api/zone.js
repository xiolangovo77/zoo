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

/** 地图地点关键词搜索（走后端代理，避免 CORS） */
export function mapSuggestion(params) {
  return request({ url: '/admin/common/map/suggestion', method: 'get', params })
}
