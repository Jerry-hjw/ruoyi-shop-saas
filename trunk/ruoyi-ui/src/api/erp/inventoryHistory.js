import request from '@/utils/request'

// 查询库存历史（流水）列表
export function listHistory(query) {
  return request({
    url: '/erp/inventoryHistory/list',
    method: 'get',
    params: query
  })
}

// 查询库存历史（流水）详细
export function getHistory(id) {
  return request({
    url: '/erp/inventoryHistory/' + id,
    method: 'get'
  })
}

// 新增库存历史（流水）
export function addHistory(data) {
  return request({
    url: '/erp/inventoryHistory',
    method: 'post',
    data: data
  })
}

// 修改库存历史（流水）
export function updateHistory(data) {
  return request({
    url: '/erp/inventoryHistory',
    method: 'put',
    data: data
  })
}

// 删除库存历史（流水）
export function delHistory(id) {
  return request({
    url: '/system/inventoryHistory/' + id,
    method: 'delete'
  })
}

// 导出库存历史（流水）
export function exportHistory(query) {
  return request({
    url: '/erp/inventoryHistory/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getHistoryDetailsData(id) {
  return request({
    url: '/system/inventoryHistory/details/' + id,
    method: 'get'
  })
}
