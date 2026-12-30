import request from '@/utils/request'

// 查询查询分类属性列表
export function listAttribute(query) {
  return request({
    url: '/shop/searchCategoryAttribute/list',
    method: 'get',
    params: query
  })
}

// 查询查询分类属性详细
export function getAttribute(id) {
  return request({
    url: '/shop/searchCategoryAttribute/' + id,
    method: 'get'
  })
}

// 新增查询分类属性
export function addAttribute(data) {
  return request({
    url: '/shop/searchCategoryAttribute',
    method: 'post',
    data: data
  })
}

// 修改查询分类属性
export function updateAttribute(data) {
  return request({
    url: '/shop/searchCategoryAttribute',
    method: 'put',
    data: data
  })
}

// 删除查询分类属性
export function delAttribute(id) {
  return request({
    url: '/shop/searchCategoryAttribute/' + id,
    method: 'delete'
  })
}

// 导出查询分类属性
export function exportAttribute(query) {
  return request({
    url: '/shop/searchCategoryAttribute/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAttributeDetailsData(id) {
  return request({
    url:'/shop/searchCategoryAttribute/details/' + id,
    method:'get',
  })
}
