import request from '@/utils/request'

export function listRole(params) {
  return request.get('/role/list', { params })
}

export function listAllRole() {
  return request.get('/role/all')
}

export function getRole(id) {
  return request.get(`/role/${id}`)
}

export function getRoleMenus(id) {
  return request.get(`/role/${id}/menus`)
}

export function addRole(data) {
  return request.post('/role/add', data)
}

export function editRole(data) {
  return request.put('/role/edit', data)
}

export function deleteRole(id) {
  return request.delete(`/role/${id}`)
}

export function saveRoleMenus(roleId, menuIds) {
  return request.put('/role/menus', { roleId, menuIds })
}