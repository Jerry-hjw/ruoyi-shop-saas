import request from '@/utils/request'

// 查询秒杀活动产品列表
export function listSecondkillProduct(query) {
  return request({
    url: '/shop/secondkillProduct/list',
    method: 'get',
    params: query
  })
}

// 查询秒杀活动产品详细
export function getSecondkillProduct(id) {
  return request({
    url: '/shop/secondkillProduct/' + id,
    method: 'get'
  })
}

// 新增秒杀活动产品
export function addSecondkillProduct(data) {
  return request({
    url: '/shop/secondkillProduct',
    method: 'post',
    data: data
  })
}

// 修改秒杀活动产品
export function updateSecondkillProduct(data) {
  return request({
    url: '/shop/secondkillProduct',
    method: 'put',
    data: data
  })
}

// 删除秒杀活动产品
export function delSecondkillProduct(id) {
  return request({
    url: '/shop/secondkillProduct/' + id,
    method: 'delete'
  })
}

// 导出秒杀活动产品
export function exportSecondkillProduct(query) {
  return request({
    url: '/shop/secondkillProduct/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSecondkillProductDetailsData(id) {
  return request({
    url:'/shop/secondkillProduct/details/' + id,
    method:'get',
  })
}

export function changeSort(id,sort) {
  const data = {
    id,
    sort
  }
  return request({
    url:'/shop/secondkillProduct',
    method:'put',
    data:data
  })
}

// 修改活动商品上架状态
export function changeShelfStatus(id, shelfStatus) {
  const data = {
    id,
    shelfStatus
  }
  return request({
    url: '/shop/secondkillProduct',
    method: 'put',
    data: data
  })
}
