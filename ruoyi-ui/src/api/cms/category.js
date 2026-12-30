import request from '@/utils/request'

// 查询文章分类列表
export function listCategory(query) {
  return request({
    url: '/cms/category/list',
    method: 'get',
    params: query
  })
}

// 查询文章分类详细
export function getCategory(id) {
  return request({
    url: '/cms/category/' + id,
    method: 'get'
  })
}

// 新增文章分类
export function addCategory(data) {
  return request({
    url: '/cms/category',
    method: 'post',
    data: data
  })
}

// 修改文章分类
export function updateCategory(data) {
  return request({
    url: '/cms/category',
    method: 'put',
    data: data
  })
}

// 删除文章分类
export function delCategory(id) {
  return request({
    url: '/cms/category/' + id,
    method: 'delete'
  })
}

// 导出文章分类
export function exportCategory(query) {
  return request({
    url: '/cms/category/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCategoryDetailsData(id) {
  return request({
    url:'/cms/category/details/' + id,
    method:'get',
  })
}
