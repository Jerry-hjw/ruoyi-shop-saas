import request from '@/utils/request'

// 查询产品属性分类列表
export function listType(query) {
  return request({
    url: '/shop/productAttribute/category/list',
    method: 'get',
    params: query
  })
}

// 查询产品属性分类详细
export function getType(id) {
  return request({
    url: '/shop/productAttribute/category/' + id,
    method: 'get'
  })
}

// 新增产品属性分类
export function addType(data) {
  return request({
    url: '/shop/productAttribute/category/add',
    method: 'post',
    data: data
  })
}

// 修改产品属性分类
export function updateType(data) {
  return request({
    url: '/shop/productAttribute/category',
    method: 'put',
    data: data
  })
}

// 删除产品属性分类
export function delType(id) {
  return request({
    url: '/shop/productAttribute/category/' + id,
    method: 'delete'
  })
}

// 导出产品属性分类
export function exportType(query) {
  return request({
    url: '/shop/productAttribute/category/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getTypeDetailsData(id) {
  return request({
    url:'/shop/productAttribute/category/details/' + id,
    method:'get',
  })
}
