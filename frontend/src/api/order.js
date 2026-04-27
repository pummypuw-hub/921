import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

export function createOrder(data) {
  return request({
    url: '/order/create',
    method: 'post',
    data
  })
}

export function cancelOrder(id) {
  return request({
    url: `/order/${id}/cancel`,
    method: 'put'
  })
}

export function confirmReceive(id) {
  return request({
    url: `/order/${id}/confirm`,
    method: 'put'
  })
}

export function payOrder(data) {
  return request({
    url: '/order/pay',
    method: 'post',
    data
  })
}

export function getOrderItems(orderId) {
  return request({
    url: `/order/${orderId}/items`,
    method: 'get'
  })
}

export function getAdminOrderList(params) {
  return request({
    url: '/admin/order/list',
    method: 'get',
    params
  })
}

export function updateOrderStatus(data) {
  return request({
    url: '/admin/order/status',
    method: 'put',
    data
  })
}

export function shipOrder(data) {
  return request({
    url: '/admin/order/ship',
    method: 'post',
    data
  })
}
