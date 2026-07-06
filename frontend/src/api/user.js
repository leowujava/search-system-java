import request from '@/utils/request'

export function listUser(params) {
  return request.get('/user/list', { params })
}

export function getUser(id) {
  return request.get(`/user/${id}`)
}

export function addUser(data) {
  return request.post('/user/add', data)
}

export function editUser(data) {
  return request.put('/user/edit', data)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

export function resetPwd(id, password) {
  return request.post('/user/resetPwd', null, { params: { id, password } })
}

export function changePassword(oldPwd, newPwd) {
  return request.post('/user/changePwd', null, { params: { oldPwd, newPwd } })
}