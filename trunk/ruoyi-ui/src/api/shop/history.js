import request from '@/utils/request'

// 查询调价单历史列表
export function listHistory(query) {
  return request({
    url: '/shop/history/list',
    method: 'get',
    params: query
  })
}

// 查询调价单历史详细
export function getHistory(id) {
  return request({
    url: '/shop/history/' + id,
    method: 'get'
  })
}

// 导出调价单历史
export function exportHistory(query) {
  return request({
    url: '/shop/history/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getHistoryDetailsData(id) {
  return request({
    url:'/shop/history/details/' + id,
    method:'get',
  })
}
