import request from '@/utils/request'

// 查询账户流水列表
export function listAccountChangeHistory(query) {
  return request({
    url: '/erp/accountChangeHistory/list',
    method: 'get',
    params: query
  })
}

// 查询账户流水详细
export function getAccountChangeHistory(id) {
  return request({
    url: '/erp/accountChangeHistory/' + id,
    method: 'get'
  })
}

// 新增账户流水
export function addAccountChangeHistory(data) {
  return request({
    url: '/erp/accountChangeHistory',
    method: 'post',
    data: data
  })
}

// 修改账户流水
export function updateAccountChangeHistory(data) {
  return request({
    url: '/erp/accountChangeHistory',
    method: 'put',
    data: data
  })
}

// 删除账户流水
export function delAccountChangeHistory(id) {
  return request({
    url: '/erp/accountChangeHistory/' + id,
    method: 'delete'
  })
}

// 导出账户流水
export function exportAccountChangeHistory(query) {
  return request({
    url: '/erp/accountChangeHistory/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAccountChangeHistoryDetailsData(id) {
  return request({
    url:'/erp/accountChangeHistory/details/' + id,
    method:'get',
  })
}
