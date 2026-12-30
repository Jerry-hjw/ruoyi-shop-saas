import request from '@/utils/request'

// 查询采购支付计划列表
export function listPlan(query) {
  return request({
    url: '/erp/purchasePaymentPlan/list',
    method: 'get',
    params: query
  })
}

// 查询采购支付计划详细
export function getPlan(id) {
  return request({
    url: '/erp/purchasePaymentPlan/' + id,
    method: 'get'
  })
}

// 新增采购支付计划
export function addPlan(data) {
  return request({
    url: '/erp/purchasePaymentPlan',
    method: 'post',
    data: data
  })
}

// 修改采购支付计划
export function updatePlan(data) {
  return request({
    url: '/erp/purchasePaymentPlan',
    method: 'put',
    data: data
  })
}

// 删除采购支付计划
export function delPlan(id) {
  return request({
    url: '/erp/purchasePaymentPlan/' + id,
    method: 'delete'
  })
}

// 导出采购支付计划
export function exportPlan(query) {
  return request({
    url: '/erp/purchasePaymentPlan/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getPlanDetailsData(id) {
  return request({
    url:'/erp/purchasePaymentPlan/details/' + id,
    method:'get',
  })
}

//获取详情数据
export function getPlanList(query) {
  return request({
    url:'/erp/purchasePaymentPlan/planList',
    method:'get',
    query:query
  })
}

//获取详情数据
export function getDetailByPurchaseId(id, type) {
  return request({
    url:'/erp/purchasePaymentPlan/details/' + id + '/' + type,
    // `/erp/purchasePaymentPlan/details/${id}/${type}`
    method:'get',
  })
}
