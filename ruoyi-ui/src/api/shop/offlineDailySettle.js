import request from '@/utils/request'

// 【查询】线下销售及到店付款日结【列表】
export function listOfflineDailySettle(query) {
  return request({
    url: '/shop/offlineDailySettle/list',
    method: 'get',
    params: query
  })
}

// 【查询】线下销售及到店付款日结【详细】
export function getOfflineDailySettle(id) {
  return request({
    url: '/shop/offlineDailySettle/' + id,
    method: 'get'
  })
}

// 【新增】线下销售及到店付款日结
export function addOfflineDailySettle(data) {
  return request({
    url: '/shop/offlineDailySettle',
    method: 'post',
    data: data
  })
}

// 【修改】线下销售及到店付款日结
export function updateOfflineDailySettle(data) {
  return request({
    url: '/shop/offlineDailySettle',
    method: 'put',
    data: data
  })
}

// 【删除】线下销售及到店付款日结
export function delOfflineDailySettle(id) {
  return request({
    url: '/shop/offlineDailySettle/' + id,
    method: 'delete'
  })
}

// 【导出】线下销售及到店付款日结
export function exportOfflineDailySettle(query) {
  return request({
    url: '/shop/offlineDailySettle/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getOfflineDailySettleDetailsData(id) {
  return request({
    url: '/shop/offlineDailySettle/details/' + id,
    method: 'get'
  })
}

export function createRecord() {
  return request({
    url: '/shop/offlineDailySettle/createRecord',
    method: 'get'
  })
}
