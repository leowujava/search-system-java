import request from '@/utils/request'

export function listSource(params) {
  return request.get('/search/source/list', { params })
}

export function getSource(id) {
  return request.get('/search/source/info', { params: { id } })
}

export function addSource(data) {
  return request.post('/search/source/add', data)
}

export function editSource(data) {
  return request.put('/search/source/edit', data)
}

export function deleteSource(id) {
  return request.delete(`/search/source/${id}`)
}

export function testConnection(id) {
  return request.post('/search/source/testConnection', null, { params: { id } })
}