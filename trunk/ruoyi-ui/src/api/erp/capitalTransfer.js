import request from '@/utils/request'

// 查询资金池：转账列表
export function listTransfer(query) {
  return request({
    url: '/erp/capitalTransfer/list',
    method: 'get',
    params: query
  })
}

// 查询资金池：转账详细
export function getTransfer(id) {
  return request({
    url: '/erp/capitalTransfer/' + id,
    method: 'get'
  })
}

// 新增资金池：转账
export function addTransfer(data) {
  return request({
    url: '/erp/capitalTransfer',
    method: 'post',
    data: data
  })
}

// 修改资金池：转账
export function updateTransfer(data) {
  return request({
    url: '/erp/capitalTransfer',
    method: 'put',
    data: data
  })
}

// 删除资金池：转账
export function delTransfer(id) {
  return request({
    url: '/erp/capitalTransfer/' + id,
    method: 'delete'
  })
}

// 导出资金池：转账
export function exportTransfer(query) {
  return request({
    url: '/erp/capitalTransfer/export',
    method: 'get',
    params: query
  })
}

//审批
export function doApprove(data) {
  return request({
    url:'/erp/capitalTransfer/approve',
    method:'put',
    data:data
  })
}
///erp/capitalDW/upload
export function doUpload(data) {
  return request({
    url:'/erp/capitalTransfer/upload',
    method:'put',
    data:data
  })
}

//审核 （老板审核）
export function doAuditor(data) {
  return request({
    url:'/erp/capitalTransfer/auditor',
    method:'put',
    data:data
  })
}

//中止
export function doCancel(data) {
  return request({
    url:'/erp/capitalTransfer/cancel',
    method:'put',
    data:data
  })
}
