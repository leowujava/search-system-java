import request from '@/utils/request'

export function listConfig(params) {
  return request.get('/search/config/list', { params })
}

export function getConfig(id) {
  return request.get('/search/config/info', { params: { id } })
}

export function addConfig(data) {
  return request.post('/search/config/add', data)
}

export function editConfig(data) {
  return request.put('/search/config/edit', data)
}

export function deleteConfig(id) {
  return request.delete(`/search/config/${id}`)
}

export function listBySource(sourceId) {
  return request.post('/search/config/listBySource', null, { params: { sourceId } })
}