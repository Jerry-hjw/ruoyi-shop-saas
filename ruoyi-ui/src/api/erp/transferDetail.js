import request from '@/utils/request'

// 查询调拨单详细列表
export function listDetail(query) {
  return request({
    url: '/system/transferDetail/list',
    method: 'get',
    params: query
  })
}

// 查询调拨单详细详细
export function getDetail(id) {
  return request({
    url: '/system/transferDetail/' + id,
    method: 'get'
  })
}

// 新增调拨单详细
export function addDetail(data) {
  return request({
    url: '/system/transferDetail',
    method: 'post',
    data: data
  })
}

// 修改调拨单详细
export function updateDetail(data) {
  return request({
    url: '/system/transferDetail',
    method: 'put',
    data: data
  })
}

// 删除调拨单详细
export function delDetail(id) {
  return request({
    url: '/system/transferDetail/' + id,
    method: 'delete'
  })
}

// 导出调拨单详细
export function exportDetail(query) {
  return request({
    url: '/system/transferDetail/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getDetailDetailsData(id) {
  return request({
    url:'/system/transferDetail/details/' + id,
    method:'get',
  })
}

