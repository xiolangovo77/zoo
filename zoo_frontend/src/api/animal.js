import request from './request'

export function getAnimalPage(params) {
  return request({ url: '/admin/animal/page', method: 'get', params })
}

export function getAnimalById(id) {
  return request({ url: `/admin/animal/${id}`, method: 'get' })
}

export function createAnimal(data) {
  return request({ url: '/admin/animal', method: 'post', data })
}

export function updateAnimal(data) {
  return request({ url: '/admin/animal', method: 'put', data })
}

export function deleteAnimal(id) {
  return request({ url: `/admin/animal/${id}`, method: 'delete' })
}
