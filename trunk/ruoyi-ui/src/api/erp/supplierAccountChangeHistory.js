import request from '@/utils/request'

// 查询【供应商账户流水】列表
export function listHistory(query) {
  return request({
    url: '/erp/supplierAccountChangeHistory/list',
    method: 'get',
    params: query
  })
}

// 查询【供应商账户流水】详细
export function getHistory(id) {
  return request({
    url: '/erp/supplierAccountChangeHistory/' + id,
    method: 'get'
  })
}

// 新增【供应商账户流水】
export function addHistory(data) {
  return request({
    url: '/erp/supplierAccountChangeHistory',
    method: 'post',
    data: data
  })
}

// 修改【供应商账户流水】
export function updateHistory(data) {
  return request({
    url: '/erp/supplierAccountChangeHistory',
    method: 'put',
    data: data
  })
}

// 删除【供应商账户流水】
export function delHistory(id) {
  return request({
    url: '/erp/supplierAccountChangeHistory/' + id,
    method: 'delete'
  })
}

// 导出【供应商账户流水】
export function exportHistory(query) {
  return request({
    url: '/erp/supplierAccountChangeHistory/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getHistoryDetailsData(id) {
  return request({
    url:'/erp/supplierAccountChangeHistory/details/' + id,
    method:'get',
  })
}
