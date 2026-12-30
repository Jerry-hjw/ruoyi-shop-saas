import request from '@/utils/request'

// 查询查询分类表列表
export function listCategory(query) {
  return request({
    url: '/shop/searchCategory/list',
    method: 'get',
    params: query
  })
}

// 查询查询分类表详细
export function getCategory(id) {
  return request({
    url: '/shop/searchCategory/' + id,
    method: 'get'
  })
}

// 新增查询分类表
export function addCategory(data) {
  return request({
    url: '/shop/searchCategory',
    method: 'post',
    data: data
  })
}

// 修改查询分类表
export function updateCategory(data) {
  return request({
    url: '/shop/searchCategory',
    method: 'put',
    data: data
  })
}

// 删除查询分类表
export function delCategory(id) {
  return request({
    url: '/shop/searchCategory/' + id,
    method: 'delete'
  })
}

// 导出查询分类表
export function exportCategory(query) {
  return request({
    url: '/shop/searchCategory/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCategoryDetailsData(id) {
  return request({
    url:'/shop/searchCategory/details/' + id,
    method:'get',
  })
}
