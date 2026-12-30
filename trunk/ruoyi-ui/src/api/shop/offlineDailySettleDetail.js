import request from '@/utils/request'

// 查询线下销售及到店付款日结详情列表
export function listOfflineDailySettleDetail(query) {
  return request({
    url: '/shop/offlineDailySettleDetail/list',
    method: 'get',
    params: query
  })
}

// 查询线下销售及到店付款日结详情详细
export function getOfflineDailySettleDetail(id) {
  return request({
    url: '/shop/offlineDailySettleDetail/' + id,
    method: 'get'
  })
}

// 新增线下销售及到店付款日结详情
export function addOfflineDailySettleDetail(data) {
  return request({
    url: '/shop/offlineDailySettleDetail',
    method: 'post',
    data: data
  })
}

// 修改线下销售及到店付款日结详情
export function updateOfflineDailySettleDetail(data) {
  return request({
    url: '/shop/offlineDailySettleDetail',
    method: 'put',
    data: data
  })
}

// 删除线下销售及到店付款日结详情
export function delOfflineDailySettleDetail(id) {
  return request({
    url: '/shop/offlineDailySettleDetail/' + id,
    method: 'delete'
  })
}

// 导出线下销售及到店付款日结详情
export function exportOfflineDailySettleDetail(query) {
  return request({
    url: '/shop/offlineDailySettleDetail/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getOfflineDailySettleDetailDetailsData(id) {
  return request({
    url: '/shop/offlineDailySettleDetail/details/' + id,
    method: 'get'
  })
}

/**
 * 线下销售及到店付款日结【审批】
 */
export function listOfflineDailySettleCheck(query) {
  return request({
    url: '/shop/offlineDailySettleDetail/check',
    method: 'get',
    params: query
  })
}

/**
 * 线下销售及到店付款日结【确认收款】
 */
export function listOfflineDailySettleConfirmPay(data) {
  return request({
    url: '/shop/offlineDailySettleDetail/confirmPay',
    method: 'put',
    data: data
  })
}
