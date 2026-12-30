import request from '@/utils/request'

// 查询【采购单】列表
export function listOrder(query) {
  return request({
    url: '/erp/purchaseOrder/list',
    method: 'get',
    params: query
  })
}

// 查询【采购单】列表
export function getPurchaseOrder(query) {
  return request({
    url: '/erp/purchaseOrder/query',
    method: 'get',
    params: query
  })
}

// 查询【采购单】详细
export function getOrder(id) {
  return request({
    url: '/erp/purchaseOrder/' + id,
    method: 'get'
  })
}

// 新增【采购单】
export function addPurchaseOrder(data) {
  return request({
    url: '/erp/purchaseOrder',
    method: 'post',
    data: data
  })
}

// 修改【采购单】
export function updatePurchaseOrder(data) {
  return request({
    url: '/erp/purchaseOrder',
    method: 'put',
    data: data
  })
}

// 删除【采购单】
export function delOrder(id) {
  return request({
    url: '/erp/purchaseOrder/' + id,
    method: 'delete'
  })
}

// 导出【采购单】
export function exportOrder(query) {
  return request({
    url: '/erp/purchaseOrder/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getOrderDetailsData(id) {
  return request({
    url:'/erp/purchaseOrder/details/' + id,
    method:'get',
  })
}

// 审核【采购单】
export function approvePurchaseOrder(query) {
  return request({
    url: '/erp/purchaseOrder/approvePurchaseOrder',
    method: 'post',
    data: query
  })
}

//取消已审核的进仓单
export function cancel(id) {
  return request({
    url:'/erp/purchaseOrder/cancel/' + id,
    method:'put',
  })
}

//导出采购单报表
export function expectReport(id) {
  return request({
    url:'/erp/purchaseOrder/exportReport/' + id,
    method:'get',
  })
}
//新增采购单付款
export function addPurchaseOrderPayment(data) {
  return request({
    url: '/erp/purchaseOrder/addPayment',
    method: 'post',
    data: data
  })
}
//获取采购单付款列表
//导出采购单报表
export function listPayment(id) {
  return request({
    url:'/erp/purchaseOrder/listPayment/' + id,
    method:'get',
  })
}


// 删除【采购单付款】
export function deletePayment(id) {
  return request({
    url: '/erp/purchaseOrder/deletePayment/' + id,
    method: 'get'
  })
}

// 更新采购单付款状态
export function updatePaymentStatus(id,status) {
  return request({
    url:'/erp/purchaseOrder/updatePaymentStatus/' + id + "/" + status,
    method:'get',
  })
}

// 修改【采购单】
export function updatePurchaseOrderDetail(data) {
  return request({
    url: '/erp/purchaseOrderDetail',
    method: 'put',
    data: data
  })
}
// 更新采购单付款状态
export function updatePurchaseOrderById(id, type) {
  return request({
    url:'/erp/purchaseOrder/updatePurchaseOrder/' + id + "/" + type ,
    method:'get',
  })
}
