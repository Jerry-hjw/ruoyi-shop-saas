import request from '@/utils/request'

// 查询秒杀活动产品列表
export function listActivityProduct(query) {
  return request({
    url: '/shop/activityProduct/list',
    method: 'get',
    params: query
  })
}

// 查询秒杀活动产品详细
export function getActivityProduct(id) {
  return request({
    url: '/shop/activityProduct/' + id,
    method: 'get'
  })
}

// 新增秒杀活动产品
export function addActivityProduct(data) {
  return request({
    url: '/shop/activityProduct',
    method: 'post',
    data: data
  })
}

// 修改秒杀活动产品
export function updateActivityProduct(data) {
  return request({
    url: '/shop/activityProduct',
    method: 'put',
    data: data
  })
}

// 删除秒杀活动产品
export function delActivityProduct(id) {
  return request({
    url: '/shop/activityProduct/' + id,
    method: 'delete'
  })
}

// 导出秒杀活动产品
export function exportActivityProduct(query) {
  return request({
    url: '/shop/activityProduct/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getActivityProductDetailsData(id) {
  return request({
    url:'/shop/activityProduct/details/' + id,
    method:'get',
  })
}

export function changeSort(id,sort) {
  const data = {
    id,
    sort
  }
  return request({
    url:'/shop/activityProduct',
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
    url: '/shop/activityProduct',
    method: 'put',
    data: data
  })
}
