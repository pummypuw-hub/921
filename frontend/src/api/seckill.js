import request from '@/utils/request'

export function getSeckillList(params) {
  return request({
    url: '/seckill/list',
    method: 'get',
    params
  })
}

export function getSeckillDetail(id) {
  return request({
    url: `/seckill/${id}`,
    method: 'get'
  })
}

export function seckillPurchase(data) {
  return request({
    url: '/seckill/purchase',
    method: 'post',
    data
  })
}

export function createSeckill(data) {
  return request({
    url: '/admin/seckill/create',
    method: 'post',
    data
  })
}

export function updateSeckill(data) {
  return request({
    url: '/admin/seckill/update',
    method: 'put',
    data
  })
}

export function deleteSeckill(id) {
  return request({
    url: `/admin/seckill/${id}`,
    method: 'delete'
  })
}

export function updateSeckillStatus(data) {
  return request({
    url: '/admin/seckill/status',
    method: 'put',
    data
  })
}
