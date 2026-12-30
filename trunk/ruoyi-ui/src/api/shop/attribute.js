import request from '@/utils/request'

//查询商品类型列表
export function listTypeName() {
  return request({
    url: '/shop/attributeType/list',
    method: 'get'
  })
}
// 查询商品属性参数列表
export function listAttribute(query) {
  return request({
    url: '/shop/attribute/list',
    method: 'get',
    params: query
  })
}

// 查询商品属性参数详细
export function getAttribute(id) {
  return request({
    url: '/shop/attribute/' + id,
    method: 'get'
  })
}

// 新增商品属性参数
export function addAttribute(data) {
  return request({
    url: '/shop/attribute',
    method: 'post',
    data: data
  })
}

// 修改商品属性参数
export function updateAttribute(data) {
  return request({
    url: '/shop/attribute',
    method: 'put',
    data: data
  })
}

// 删除商品属性参数
export function delAttribute(id) {
  return request({
    url: '/shop/attribute/' + id,
    method: 'delete'
  })
}

// 导出商品属性参数
export function exportAttribute(query) {
  return request({
    url: '/shop/attribute/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAttributeDetailsData(id) {
  return request({
    url:'/shop/attribute/details/' + id,
    method:'get',
  })
}
