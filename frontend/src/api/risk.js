import request from '@/utils/request'

export function getRiskList(params) {
  return request({
    url: '/admin/risk/list',
    method: 'get',
    params
  })
}

export function getRiskDetail(id) {
  return request({
    url: `/admin/risk/${id}`,
    method: 'get'
  })
}

export function processRisk(data) {
  return request({
    url: '/admin/risk/process',
    method: 'post',
    data
  })
}

export function getRiskStats() {
  return request({
    url: '/admin/risk/stats',
    method: 'get'
  })
}
