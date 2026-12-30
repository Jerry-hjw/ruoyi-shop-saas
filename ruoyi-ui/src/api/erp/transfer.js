import request from '@/utils/request'

// 查询调拨单列表
export function listTransfer(query) {
  return request({
    url: '/erp/transfer/list',
    method: 'get',
    params: query
  })
}


// 新增调拨单
export function addTransfer(data) {
  return request({
    url: '/erp/transfer/',
    method: 'post',
    data: data
  })
}

// 修改调拨单
export function updateTransfer(data) {
  return request({
    url: '/erp/transfer',
    method: 'put',
    data: data
  })
}

// 删除调拨单
export function delTransfer(id) {
  return request({
    url: '/erp/transfer/' + id,
    method: 'delete'
  })
}

// 导出调拨单
export function exportTransfer(query) {
  return request({
    url: '/erp/transfer/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getTransferDetailsData(id) {
  return request({
    url:'/erp/transfer/details/' + id,
    method:'get',
  })
}

export function approveTransfer(data) {
  return request({
    url: '/erp/transfer/approveTransfer',
    method: 'get',
    params: data
  })
}

//取消已审核的调拨单
export function cancel(id) {
  return request({
    url:'/erp/transfer/cancel/' + id,
    method:'put',
  })
}


