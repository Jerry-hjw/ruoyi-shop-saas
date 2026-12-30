import request from '@/utils/request'

// 查询流水调整列表
export function listAdjustCurrentAccount(query) {
  return request({
    url: '/shop/adjustCurrentAccount/list',
    method: 'get',
    params: query
  })
}

// 查询流水调整详细
export function getAdjustCurrentAccount(id) {
  return request({
    url: '/shop/adjustCurrentAccount/' + id,
    method: 'get'
  })
}

// 新增流水调整
export function addAdjustCurrentAccount(data) {
  return request({
    url: '/shop/adjustCurrentAccount',
    method: 'post',
    data: data
  })
}

// 修改流水调整
export function updateAdjustCurrentAccount(data) {
  return request({
    url: '/shop/adjustCurrentAccount',
    method: 'put',
    data: data
  })
}

// 删除流水调整
export function delAdjustCurrentAccount(id) {
  return request({
    url: '/shop/adjustCurrentAccount/' + id,
    method: 'delete'
  })
}

// 导出流水调整
export function exportAdjustCurrentAccount(query) {
  return request({
    url: '/shop/adjustCurrentAccount/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAdjustCurrentAccountDetailsData(id) {
  return request({
    url:'/shop/adjustCurrentAccount/details/' + id,
    method:'get',
  })
}
