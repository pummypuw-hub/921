import request from '@/utils/request'

export function getCouponList(params) {
  return request({
    url: '/coupon/list',
    method: 'get',
    params
  })
}

export function getMyCoupons(params) {
  return request({
    url: '/coupon/my',
    method: 'get',
    params
  })
}

export function receiveCoupon(id) {
  return request({
    url: `/coupon/receive/${id}`,
    method: 'post'
  })
}

export function createCoupon(data) {
  return request({
    url: '/admin/coupon/create',
    method: 'post',
    data
  })
}

export function updateCoupon(data) {
  return request({
    url: '/admin/coupon/update',
    method: 'put',
    data
  })
}

export function deleteCoupon(id) {
  return request({
    url: `/admin/coupon/${id}`,
    method: 'delete'
  })
}

export function updateCouponStatus(data) {
  return request({
    url: '/admin/coupon/status',
    method: 'put',
    data
  })
}
