import request from '@/utils/request'

export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'get'
  })
}

export function addToCart(data) {
  return request({
    url: '/cart/add',
    method: 'post',
    data
  })
}

export function updateCart(data) {
  return request({
    url: '/cart/update',
    method: 'put',
    data
  })
}

export function deleteCart(ids) {
  return request({
    url: '/cart/delete',
    method: 'delete',
    data: ids
  })
}

export function updateCartChecked(data) {
  return request({
    url: '/cart/checked',
    method: 'put',
    data
  })
}
