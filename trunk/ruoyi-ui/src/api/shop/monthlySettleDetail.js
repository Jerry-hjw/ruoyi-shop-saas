import request from '@/utils/request'

// 查询商城日结详情列表
export function listMonthlySettleDetail(query) {
  return request({
    url: '/shop/monthlySettleDetail/list',
    method: 'get',
    params: query
  })
}

// 查询商城日结详情详细
export function getMonthlySettleDetail(id) {
  return request({
    url: '/shop/monthlySettleDetail/' + id,
    method: 'get'
  })
}

// 新增商城日结详情
export function addMonthlySettleDetail(data) {
  return request({
    url: '/shop/monthlySettleDetail',
    method: 'post',
    data: data
  })
}

// 修改商城日结详情
export function updateMonthlySettleDetail(data) {
  return request({
    url: '/shop/monthlySettleDetail',
    method: 'put',
    data: data
  })
}

// 删除商城日结详情
export function delMonthlySettleDetail(id) {
  return request({
    url: '/shop/monthlySettleDetail/' + id,
    method: 'delete'
  })
}

// 导出商城日结详情
export function exportMonthlySettleDetail(query) {
  return request({
    url: '/shop/monthlySettleDetail/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getMonthlySettleDetailDetailsData(id) {
  return request({
    url: '/shop/monthlySettleDetail/details/' + id,
    method: 'get'
  })
}
