import request from '@/utils/request'

// 查询
export function listExchange(query) {
  return request({
    url: '/shop/changeExchange/list',
    method: 'get',
    params: query
  })
}

// 新增
export function addExchange(data) {
  return request({
    url: '/shop/changeExchange',
    method: 'post',
    data: data
  })
}

// 修改
export function updateExchange(data) {
  return request({
    url: '/shop/changeExchange',
    method: 'put',
    data: data
  })
}

// 获取详细
export function getExchangeDetail(id) {
  return request({
    url: '/shop/changeExchange/'+id,
    method: 'get'
  })
}

// 导出
export function exportExchange(query) {
  return request({
    url: '/shop/changeExchange/export',
    method: 'get',
    params: query
  })
}

// 审核
export function approveExchange(data) {
  return request({
    url: '/shop/changeExchange/doApprove',
    method: 'put',
    data:data
  })
}

export function auditChangeExchange(data) {
  return request({
    url: '/shop/changeExchange/doApprove',
    method: 'put',
    data:data
  })
}

export function cancelChangeExchange(data) {
  return request({
    url: '/shop/changeExchange/doCancel',
    method: 'put',
    data:data
  })
}




