import request from '@/utils/request'

// 查询列表
export function listOrder(query) {
  return request({
    url: '/erp/b2bPurchaseOrder/list',
    method: 'get',
    params: query
  })
}

// 查询详细
export function getB2bOrderDetail(id) {
  return request({
    url: '/erp/b2bPurchaseOrder/b2b/' + id,
    method: 'get'
  })
}

// 查询详细
export function getOrder(id) {
  return request({
    url: '/erp/b2bPurchaseOrder/' + id,
    method: 'get'
  })
}

// 修改
export function editOrder(data) {
  return request({
    url: '/erp/b2bPurchaseOrder',
    method: 'post',
    data: data
  })
}

// 审核【内部采购单】
export function approveOrder(query) {
  return request({
    url: '/erp/b2bPurchaseOrder/approvePurchaseOrder',
    method: 'post',
    data: query
  })
}

//导出内部采购单报表
export function exportReport(id) {
  return request({
    url:'/erp/b2bPurchaseOrder/exportReport/' + id,
    method:'get',
  })
}
//确认内部采购单报表
export function confirm(query) {
  return request({
    url:'/erp/b2bPurchaseOrder/confirm',
    method:'post',
    data: query
  })
}

// 拒绝确认【内部采购单】
export function rejectConfirm(query) {
  return request({
    url: '/erp/b2bPurchaseOrder/rejectConfirm',
    method: 'post',
    data: query
  })
}

// 进仓-选择内部采购单时-选择列表
export function b2bPurchaseList(query) {
  return request({
    url: '/erp/b2bPurchaseOrder/b2bPurchaseList',
    method: 'get',
    params: query
  })
}
