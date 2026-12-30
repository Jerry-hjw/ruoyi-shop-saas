import request from '@/utils/request'

// 查询加盟商月结（总）列表
export function listRebateMonthlySettleTotal(query) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/list',
    method: 'get',
    params: query
  })
}

// 查询加盟商月结（总）详细
export function getRebateMonthlySettleTotal(id) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/' + id,
    method: 'get'
  })
}

// 新增加盟商月结（总）
export function addRebateMonthlySettleTotal(data) {
  return request({
    url: '/shop/rebateMonthlySettleTotal',
    method: 'post',
    data: data
  })
}

// 修改加盟商月结（总）
export function updateRebateMonthlySettleTotal(data) {
  return request({
    url: '/shop/rebateMonthlySettleTotal',
    method: 'put',
    data: data
  })
}

// 删除加盟商月结（总）
export function delRebateMonthlySettleTotal(id) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/' + id,
    method: 'delete'
  })
}

// 导出加盟商月结（总）
export function exportRebateMonthlySettleTotal(query) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getRebateMonthlySettleTotalDetailsData(id) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/details/' + id,
    method: 'get'
  })
}

// 【审批】加盟商月结
export function rebateMonthlySettleApproveTotal(data) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/approve',
    method: 'put',
    data: data
  })
}

// 结算
export function exportRebateMonthlySettleTotalSettle() {
  return request({
    url: '/shop/rebateMonthlySettleTotal/settle',
    method: 'get'
  })
}

// 再次结算
export function exportRebateMonthlySettleTotalSettleAgain(id) {
  return request({
    url: '/shop/rebateMonthlySettleTotal/settleAgain/' + id,
    method: 'get'
  })
}
