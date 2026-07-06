import request from '@/utils/request'

export function listTask(params) {
  return request.get('/search/task/list', { params })
}

export function getTask(id) {
  return request.get('/search/task/info', { params: { id } })
}

export function addTask(data) {
  return request.post('/search/task/add', data)
}

export function editTask(data) {
  return request.put('/search/task/edit', data)
}

export function deleteTask(id) {
  return request.delete(`/search/task/${id}`)
}

export function startTask(id) {
  return request.post('/search/task/start', null, { params: { id } })
}

export function stopTask(id) {
  return request.post('/search/task/stop', null, { params: { id } })
}