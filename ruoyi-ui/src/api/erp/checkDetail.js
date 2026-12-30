import request from '@/utils/request'

// 查询盘点单详情列表
export function listDetail(query) {
  return request({
    url: '/system/checkDetail/list',
    method: 'get',
    params: query
  })
}

// 查询盘点单详情详细
export function getDetail(id) {
  return request({
    url: '/system/checkDetail/' + id,
    method: 'get'
  })
}

// 新增盘点单详情
export function addDetail(data) {
  return request({
    url: '/system/checkDetail',
    method: 'post',
    data: data
  })
}

// 修改盘点单详情
export function updateDetail(data) {
  return request({
    url: '/system/checkDetail',
    method: 'put',
    data: data
  })
}

// 删除盘点单详情
export function delDetail(id) {
  return request({
    url: '/system/checkDetail/' + id,
    method: 'delete'
  })
}

// 导出盘点单详情
export function exportDetail(query) {
  return request({
    url: '/system/checkDetail/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getDetailDetailsData(id) {
  return request({
    url:'/system/checkDetail/details/' + id,
    method:'get',
  })
}
