import request from '@/utils/request'

export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'get'
  })
}

export function getSkuList(productId) {
  return request({
    url: `/product/${productId}/sku`,
    method: 'get'
  })
}

export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export function getHotProducts(limit = 10) {
  return request({
    url: '/product/hot',
    method: 'get',
    params: { limit }
  })
}

export function getNewProducts(limit = 10) {
  return request({
    url: '/product/new',
    method: 'get',
    params: { limit }
  })
}

export function createProduct(data) {
  return request({
    url: '/admin/product/create',
    method: 'post',
    data
  })
}

export function updateProduct(data) {
  return request({
    url: '/admin/product/update',
    method: 'put',
    data
  })
}

export function deleteProduct(id) {
  return request({
    url: `/admin/product/${id}`,
    method: 'delete'
  })
}

export function updateProductStatus(data) {
  return request({
    url: '/admin/product/status',
    method: 'put',
    data
  })
}
