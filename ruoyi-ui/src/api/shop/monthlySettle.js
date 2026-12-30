import request from '@/utils/request'

// 查询商城日结列表
export function listMonthlySettle(query) {
  return request({
    url: '/shop/monthlySettle/list',
    method: 'get',
    params: query
  })
}

// 查询商城日结详细
export function getMonthlySettle(id) {
  return request({
    url: '/shop/monthlySettle/' + id,
    method: 'get'
  })
}

// 新增商城日结
export function addMonthlySettle(data) {
  return request({
    url: '/shop/monthlySettle',
    method: 'post',
    data: data
  })
}

// 修改商城日结
export function updateMonthlySettle(data) {
  return request({
    url: '/shop/monthlySettle',
    method: 'put',
    data: data
  })
}

// 删除商城日结
export function delMonthlySettle(id) {
  return request({
    url: '/shop/monthlySettle/' + id,
    method: 'delete'
  })
}

// 导出商城日结
export function exportMonthlySettle(query) {
  return request({
    url: '/shop/monthlySettle/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getMonthlySettleDetailsData(id) {
  return request({
    url: '/shop/monthlySettle/details/' + id,
    method: 'get'
  })
}

/**
 * 审批
 */
export function monthlySettleCheck(query) {
  return request({
    url: '/shop/monthlySettle/check',
    method: 'get',
    params: query
  })
}
