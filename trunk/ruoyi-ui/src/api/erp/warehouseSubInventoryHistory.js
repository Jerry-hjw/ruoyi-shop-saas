import request from '@/utils/request'

// 查询库存历史（流水）列表
export function listHistory(query) {
  return request({
    url: '/erp/subInventoryHistory/list',
    method: 'get',
    params: query
  })
}

// 查询库存历史（流水）详细
export function getHistory(id) {
  return request({
    url: '/erp/subInventoryHistory/' + id,
    method: 'get'
  })
}


// 导出库存历史（流水）
export function exportHistory(query) {
  return request({
    url: '/erp/subInventoryHistory/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getHistoryDetailsData(id) {
  return request({
    url: '/system/subInventoryHistory/details/' + id,
    method: 'get'
  })
}
