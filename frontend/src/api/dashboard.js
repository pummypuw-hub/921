import request from '@/utils/request'

export function getSalesStats() {
  return request({
    url: '/admin/dashboard/sales',
    method: 'get'
  })
}

export function getOrderStats() {
  return request({
    url: '/admin/dashboard/orders',
    method: 'get'
  })
}

export function getUserStats() {
  return request({
    url: '/admin/dashboard/users',
    method: 'get'
  })
}

export function getProductStats() {
  return request({
    url: '/admin/dashboard/products',
    method: 'get'
  })
}

export function getSalesTrend(params) {
  return request({
    url: '/admin/dashboard/sales-trend',
    method: 'get',
    params
  })
}

export function getHotProducts(params) {
  return request({
    url: '/admin/dashboard/hot-products',
    method: 'get',
    params
  })
}

export function getCategorySales() {
  return request({
    url: '/admin/dashboard/category-sales',
    method: 'get'
  })
}
