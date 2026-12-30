import request from '@/utils/request'

// 查询商品分类列表
export function listCategory(query) {
  return request({
    url: '/shop/category/list',
    method: 'get',
    params: query
  })
}

// 查询商品分类详细
export function getCategory(id) {
  return request({
    url: '/shop/category/' + id,
    method: 'get'
  })
}

// 新增商品分类
export function addCategory(data) {
  return request({
    url: '/shop/category',
    method: 'post',
    data: data
  })
}

// 修改商品分类
export function updateCategory(data) {
  return request({
    url: '/shop/category',
    method: 'put',
    data: data
  })
}

// 修改商品分类
export function changeStatus(data) {
  return request({
    url: '/shop/category/changeStatus',
    method: 'put',
    data: data
  })
}

// 删除商品分类
export function delCategory(id) {
  return request({
    url: '/shop/category/' + id,
    method: 'delete'
  })
}

// 导出商品分类
export function exportCategory(query) {
  return request({
    url: '/shop/category/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCategoryDetailsData(id) {
  return request({
    url: '/shop/category/details/' + id,
    method: 'get',
  })
}
//查询筛选属性列表
export function listAttributeType(query) {
  return request({
    url: '/shop/typeattribute/list',
    method: 'get',
    params: query
  })
}
