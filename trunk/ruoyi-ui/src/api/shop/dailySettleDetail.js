import request from '@/utils/request'

// 查询商城日结详情列表
export function listDailySettleDetail(query) {
  return request({
    url: '/shop/dailySettleDetail/list',
    method: 'get',
    params: query
  })
}

// 查询商城日结详情详细
export function getDailySettleDetail(id) {
  return request({
    url: '/shop/dailySettleDetail/' + id,
    method: 'get'
  })
}

// 新增商城日结详情
export function addDailySettleDetail(data) {
  return request({
    url: '/shop/dailySettleDetail',
    method: 'post',
    data: data
  })
}

// 修改商城日结详情
export function updateDailySettleDetail(data) {
  return request({
    url: '/shop/dailySettleDetail',
    method: 'put',
    data: data
  })
}

// 删除商城日结详情
export function delDailySettleDetail(id) {
  return request({
    url: '/shop/dailySettleDetail/' + id,
    method: 'delete'
  })
}

// 导出商城日结详情
export function exportDailySettleDetail(query) {
  return request({
    url: '/shop/dailySettleDetail/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getDailySettleDetailDetailsData(id) {
  return request({
    url:'/shop/dailySettleDetail/details/' + id,
    method:'get',
  })
}
