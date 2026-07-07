import request from '@/utils/request'

// 操作日志
export function listOperLog(params) {
  return request.get('/monitor/operlog/list', { params })
}

export function exportOperLog(params) {
  return request.post('/monitor/operlog/export', params)
}

export function deleteOperLog(id) {
  return request.delete(`/monitor/operlog/${id}`)
}

export function cleanOperLog() {
  return request.delete('/monitor/operlog/clean')
}

export function getOperLogStats() {
  return request.get('/monitor/operlog/statistics')
}

// 登录日志
export function listLoginLog(params) {
  return request.get('/monitor/loginlog/list', { params })
}

export function deleteLoginLog(id) {
  return request.delete(`/monitor/loginlog/${id}`)
}

export function cleanLoginLog() {
  return request.delete('/monitor/loginlog/clean')
}

export function getLoginLogStats() {
  return request.get('/monitor/loginlog/statistics')
}