import request from '@/utils/request'

export function search(data) {
  return request({
    url: '/search/v1/query',
    method: 'post',
    data
  })
}