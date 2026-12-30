import request from '@/utils/request'

// 查询采购支付管理列表
export function listPurchasePaymentApply(query) {
  return request({
    url: '/erp/purchasePaymentApply/list',
    method: 'get',
    params: query
  })
}

// 查询采购支付管理详细
export function getPurchasePaymentApply(id) {
  return request({
    url: '/erp/purchasePaymentApply/' + id,
    method: 'get'
  })
}

// 新增采购支付管理
export function addPurchasePaymentApply(data) {
  return request({
    url: '/erp/purchasePaymentApply',
    method: 'post',
    data: data
  })
}

// 修改采购支付管理
export function updatePurchasePaymentApply(data) {
  return request({
    url: '/erp/purchasePaymentApply',
    method: 'put',
    data: data
  })
}

// 删除采购支付管理
export function delPurchasePaymentApply(id) {
  return request({
    url: '/erp/purchasePaymentApply/' + id,
    method: 'delete'
  })
}

// 导出采购支付管理
export function exportPurchasePaymentApply(query) {
  return request({
    url: '/erp/purchasePaymentApply/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getPurchasePaymentApplyDetailsData(id) {
  return request({
    url:'/erp/purchasePaymentApply/details/' + id,
    method:'get',
  })
}


// 查询【采购计划】详细
export function getDetailsById(id) {
  return request({
    url: '/erp/purchasePaymentApply/purchasePaymentDetails/' + id,
    method: 'get'
  })
}


//审批
export function doApprove(data) {
  return request({
    url:'/erp/purchasePaymentApply/approve',
    method:'put',
    data:data
  })
}
///erp/capitalDW/upload
export function doUpload(data) {
  return request({
    url:'/erp/purchasePaymentApply/upload',
    method:'put',
    data:data
  })
}

//审核 （老板审核）
export function doAuditor(data) {
  return request({
    url:'/erp/purchasePaymentApply/auditor',
    method:'put',
    data:data
  })
}

//中止
export function doCancel(data) {
  return request({
    url:'/erp/purchasePaymentApply/cancel',
    method:'put',
    data:data
  })
}
