import request from '@/utils/request'
export function getRateSetting(params) {
  return request({
    url:'/shop/rate/list/',
    method:'get',
    params: params
  })
}

export function updateRateSetting(data) {
  return request({
    url:'/shop/rate',
    method:'put',
    data:data
  })
}

// 新增商城税率模板
export function addRateSetting(data) {
  return request({
    url: '/shop/rate',
    method: 'post',
    data: data
  })
}
