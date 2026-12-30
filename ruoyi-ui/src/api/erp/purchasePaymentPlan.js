import request from '@/utils/request'

// 查询采购支付计划列表
export function listPurchasePaymentPlan(query) {
  return request({
    url: '/erp/purchasePaymentPlan/list',
    method: 'get',
    params: query
  })
}

// 查询采购支付计划详细
export function getPurchasePaymentPlan(id) {
  return request({
    url: '/erp/purchasePaymentPlan/' + id,
    method: 'get'
  })
}

// 新增采购支付计划
export function addPurchasePaymentPlan(data) {
  return request({
    url: '/erp/purchasePaymentPlan',
    method: 'post',
    data: data
  })
}

// 修改采购支付计划
export function updatePurchasePaymentPlan(data) {
  return request({
    url: '/erp/purchasePaymentPlan',
    method: 'put',
    data: data
  })
}

// 删除采购支付计划
export function delPurchasePaymentPlan(id) {
  return request({
    url: '/erp/purchasePaymentPlan/' + id,
    method: 'delete'
  })
}

// 导出采购支付计划
export function exportPurchasePaymentPlan(query) {
  return request({
    url: '/erp/purchasePaymentPlan/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getPurchasePaymentPlanDetailsData(id) {
  return request({
    url:'/erp/purchasePaymentPlan/details/' + id,
    method:'get',
  })
}

//获取详情数据
export function savePurchasePlan(data) {
  return request({
    url:'/erp/purchasePaymentPlan/save' ,
    method:'post',
    data
  })
}
