import request from '@/utils/request'

// 查询货币汇率列表
export function listRate(query) {
  return request({
    url: '/tx/rate/list',
    method: 'get',
    params: query
  })
}

// 查询货币汇率详细
export function getRate(id) {
  return request({
    url: '/tx/rate/' + id,
    method: 'get'
  })
}

// 新增货币汇率
export function addRate(data) {
  return request({
    url: '/tx/rate',
    method: 'post',
    data: data
  })
}

// 修改货币汇率
export function updateRate(data) {
  return request({
    url: '/tx/rate',
    method: 'put',
    data: data
  })
}

// 删除货币汇率
export function delRate(id) {
  return request({
    url: '/tx/rate/' + id,
    method: 'delete'
  })
}

// 导出货币汇率
export function exportRate(query) {
  return request({
    url: '/tx/rate/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getRateDetailsData(id) {
  return request({
    url:'/tx/rate/details/' + id,
    method:'get',
  })
}
