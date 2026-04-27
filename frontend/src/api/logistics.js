import request from '@/utils/request'

export function getLogisticsByOrderId(orderId) {
  return request({
    url: `/logistics/order/${orderId}`,
    method: 'get'
  })
}

export function getLogisticsList(params) {
  return request({
    url: '/admin/logistics/list',
    method: 'get',
    params
  })
}

export function createLogistics(data) {
  return request({
    url: '/admin/logistics/create',
    method: 'post',
    data
  })
}

export function updateLogistics(data) {
  return request({
    url: '/admin/logistics/update',
    method: 'put',
    data
  })
}
