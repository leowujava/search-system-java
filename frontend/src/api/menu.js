import request from '@/utils/request'

export function listMenu(params) {
  return request.get('/menu/list', { params })
}

export function getMenuTree() {
  return request.get('/menu/tree')
}

export function listMenuByPermission() {
  return request.get('/menu/treeByPermission')
}

export function addMenu(data) {
  return request.post('/menu/add', data)
}

export function editMenu(data) {
  return request.put('/menu/edit', data)
}

export function deleteMenu(id) {
  return request.delete(`/menu/${id}`)
}