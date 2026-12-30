import request from '@/utils/request'

// 查询资金池:子流水列表
export function listLog(query) {
  return request({
    url: '/erp/capitalSubLog/list',
    method: 'get',
    params: query
  })
}

// 查询资金池:子流水详细
export function getLog(id) {
  return request({
    url: '/erp/capitalSubLog/' + id,
    method: 'get'
  })
}

// 新增资金池:子流水
export function addLog(data) {
  return request({
    url: '/erp/capitalSubLog',
    method: 'post',
    data: data
  })
}

// 修改资金池:子流水
export function updateLog(data) {
  return request({
    url: '/erp/capitalSubLog',
    method: 'put',
    data: data
  })
}

// 删除资金池:子流水
export function delLog(id) {
  return request({
    url: '/erp/capitalSubLog/' + id,
    method: 'delete'
  })
}

// 导出资金池:子流水
export function exportLog(query) {
  return request({
    url: '/erp/capitalSubLog/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getLogDetailsData(id) {
  return request({
    url:'/erp/capitalSubLog/details/' + id,
    method:'get',
  })
}
