import request from '@/utils/request'

// 查询调节单详情列表
export function listDetail(query) {
  return request({
    url: '/system/adjustDetail/list',
    method: 'get',
    params: query
  })
}

// 查询调节单详情详细
export function getDetail(id) {
  return request({
    url: '/system/adjustDetail/' + id,
    method: 'get'
  })
}

// 新增调节单详情
export function addDetail(data) {
  return request({
    url: '/system/adjustDetail',
    method: 'post',
    data: data
  })
}

// 修改调节单详情
export function updateDetail(data) {
  return request({
    url: '/system/adjustDetail',
    method: 'put',
    data: data
  })
}

// 删除调节单详情
export function delDetail(id) {
  return request({
    url: '/system/adjustDetail/' + id,
    method: 'delete'
  })
}

// 导出调节单详情
export function exportDetail(query) {
  return request({
    url: '/system/adjustDetail/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getDetailDetailsData(id) {
  return request({
    url:'/system/adjustDetail/details/' + id,
    method:'get',
  })
}
