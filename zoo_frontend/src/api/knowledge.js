import request from './request'

export function getKnowledgePage(params) {
  return request({ url: '/admin/knowledge/doc/page', method: 'get', params })
}

export function getKnowledgeById(id) {
  return request({ url: `/admin/knowledge/doc/${id}`, method: 'get' })
}

export function createKnowledge(data) {
  return request({ url: '/admin/knowledge/doc', method: 'post', data })
}

export function updateKnowledge(data) {
  return request({ url: '/admin/knowledge/doc', method: 'put', data })
}

export function deleteKnowledge(id) {
  return request({ url: `/admin/knowledge/doc/${id}`, method: 'delete' })
}
