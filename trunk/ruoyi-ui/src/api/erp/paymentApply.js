import request from '@/utils/request'

// 查询采购支付列表
export function listApply(query) {
  return request({
    url: '/erp/purchasePaymentApply/list',
    method: 'get',
    params: query
  })
}

// 查询采购支付详细
export function getApply(id) {
  return request({
    url: '/erp/purchasePaymentApply/' + id,
    method: 'get'
  })
}

// 新增采购支付
export function addApply(data) {
  return request({
    url: '/erp/purchasePaymentApply',
    method: 'post',
    data: data
  })
}

// 修改采购支付
export function updateApply(data) {
  return request({
    url: '/erp/purchasePaymentApply',
    method: 'put',
    data: data
  })
}

// 删除采购支付
export function delApply(id) {
  return request({
    url: '/erp/purchasePaymentApply/' + id,
    method: 'delete'
  })
}

// 导出采购支付
export function exportApply(query) {
  return request({
    url: '/erp/purchasePaymentApply/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getApplyDetailsData(id) {
  return request({
    url:'/erp/purchasePaymentApply/details/' + id,
    method:'get',
  })
}
