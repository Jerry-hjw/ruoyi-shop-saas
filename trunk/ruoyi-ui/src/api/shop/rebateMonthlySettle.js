import request from '@/utils/request'

// 查询加盟商月结列表
export function listRebateMonthlySettle(query) {
  return request({
    url: '/shop/rebateMonthlySettle/list',
    method: 'get',
    params: query
  })
}

// 查询加盟商月结详细
export function getRebateMonthlySettle(id) {
  return request({
    url: '/shop/rebateMonthlySettle/' + id,
    method: 'get'
  })
}

// 【审批】加盟商月结
export function rebateMonthlySettleApprove(data) {
  return request({
    url: '/shop/rebateMonthlySettle/approve',
    method: 'put',
    data: data
  })
}

// 查询加盟商月结详细
export function getRebateMonthlySettleDetailList(query) {
  return request({
    url: '/shop/rebateMonthlySettle/detail/list',
    method: 'get',
    params: query
  })
}

// 导出加盟商月结详细
export function exportRebateMonthlySettleDetailList(query) {
  return request({
    url: '/shop/rebateMonthlySettle/detail/export',
    method: 'get',
    params: query
  })
}

// 新增加盟商月结
export function addRebateMonthlySettle(data) {
  return request({
    url: '/shop/rebateMonthlySettle',
    method: 'post',
    data: data
  })
}

// 修改加盟商月结
export function updateRebateMonthlySettle(data) {
  return request({
    url: '/shop/rebateMonthlySettle',
    method: 'put',
    data: data
  })
}

// 删除加盟商月结
export function delRebateMonthlySettle(id) {
  return request({
    url: '/shop/rebateMonthlySettle/' + id,
    method: 'delete'
  })
}

// 导出加盟商月结
export function exportRebateMonthlySettle(query) {
  return request({
    url: '/shop/rebateMonthlySettle/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getRebateMonthlySettleDetailsData(id) {
  return request({
    url: '/shop/rebateMonthlySettle/details/' + id,
    method: 'get'
  })
}

export function getAllianceSettledMonth() {
  return request({
    url: '/shop/rebateMonthlySettle/getAllianceSettledMonth',
    method: 'get'
  })
}

// 再次结算
export function rebateMonthlySettleAgain(data) {
  return request({
    url: '/shop/rebateMonthlySettle/settleAgain',
    method: 'post',
    data: data
  })
}
