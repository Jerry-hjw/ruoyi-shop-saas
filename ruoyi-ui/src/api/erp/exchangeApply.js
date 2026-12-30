import request from '@/utils/request'

// 查询计划换汇列表
export function listExchangeApply(query) {
  return request({
    url: '/erp/exchangeApply/list',
    method: 'get',
    params: query
  })
}

// 查询计划换汇详细
export function getExchangeApply(id) {
  return request({
    url: '/erp/exchangeApply/' + id,
    method: 'get'
  })
}

// 新增计划换汇
export function addExchangeApply(data) {
  return request({
    url: '/erp/exchangeApply',
    method: 'post',
    data: data
  })
}

// 修改计划换汇
export function updateExchangeApply(data) {
  return request({
    url: '/erp/exchangeApply',
    method: 'put',
    data: data
  })
}

// 删除计划换汇
export function delExchangeApply(id) {
  return request({
    url: '/erp/exchangeApply/' + id,
    method: 'delete'
  })
}

// 导出计划换汇
export function exportApply(query) {
  return request({
    url: '/erp/exchangeApply/export',
    method: 'get',
    params: query
  })
}


//审批
export function doApprove(data) {
  return request({
    url:'/erp/exchangeApply/approve',
    method:'put',
    data:data
  })
}
///erp/capitalDW/upload
export function doUpload(data) {
  return request({
    url:'/erp/exchangeApply/upload',
    method:'put',
    data:data
  })
}

//审核 （老板审核）
export function doAuditor(data) {
  return request({
    url:'/erp/exchangeApply/auditor',
    method:'put',
    data:data
  })
}

//中止
export function doCancel(data) {
  return request({
    url:'/erp/exchangeApply/cancel',
    method:'put',
    data:data
  })
}
