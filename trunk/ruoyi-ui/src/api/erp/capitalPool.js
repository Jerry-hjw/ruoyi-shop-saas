import request from '@/utils/request'

// 查询资金池列表
export function listPool(query) {
  return request({
    url: '/erp/capitalPool/list',
    method: 'get',
    params: query
  })
}

// 查询资金池汇总数据
export function summaryPool(query) {
  return request({
    url: '/erp/capitalPool/summary',
    method: 'get',
    params: query
  })
}

// 查询资金池详细
export function getPool(id) {
  return request({
    url: '/erp/capitalPool/' + id,
    method: 'get'
  })
}

// 新增资金池
export function addPool(data) {
  return request({
    url: '/erp/capitalPool',
    method: 'post',
    data: data
  })
}

// 修改资金池
export function updatePool(data) {
  return request({
    url: '/erp/capitalPool',
    method: 'put',
    data: data
  })
}

// 删除资金池
export function delPool(id) {
  return request({
    url: '/erp/capitalPool/' + id,
    method: 'delete'
  })
}

// 导出资金池
export function exportPool(query) {
  return request({
    url: '/erp/capitalPool/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getPoolDetailsData(id) {
  return request({
    url:'/erp/capitalPool/details/' + id,
    method:'get',
  })
}
