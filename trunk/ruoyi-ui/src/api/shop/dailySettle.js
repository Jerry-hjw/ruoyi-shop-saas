import request from '@/utils/request'

// 查询商城日结列表
export function listDailySettle(query) {
  return request({
    url: '/shop/dailySettle/list',
    method: 'get',
    params: query
  })
}

// 查询商城日结详细
export function getDailySettle(id) {
  return request({
    url: '/shop/dailySettle/' + id,
    method: 'get'
  })
}

// 新增商城日结
export function addDailySettle(data) {
  return request({
    url: '/shop/dailySettle',
    method: 'post',
    data: data
  })
}

// 修改商城日结
export function updateDailySettle(data) {
  return request({
    url: '/shop/dailySettle',
    method: 'put',
    data: data
  })
}

// 删除商城日结
export function delDailySettle(id) {
  return request({
    url: '/shop/dailySettle/' + id,
    method: 'delete'
  })
}

// 导出商城日结
export function exportDailySettle(query) {
  return request({
    url: '/shop/dailySettle/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getDailySettleDetailsData(id) {
  return request({
    url: '/shop/dailySettle/details/' + id,
    method: 'get'
  })
}

/**
 * 审批
 */
export function dailySettleCheck(query) {
  return request({
    url: '/shop/dailySettle/check',
    method: 'get',
    params: query
  })
}
