import request from '@/utils/request'

// 查询商城运费模板列表
export function listTemplate(query) {
  return request({
    url: '/shop/template/list',
    method: 'get',
    params: query
  })
}

// 查询商城运费模板列表
export function listAllTemplate(query) {
  return request({
    url: '/shop/template/listAll',
    method: 'get',
    params: query
  })
}

// 查询商城运费模板详细
export function getTemplate(id) {
  return request({
    url: '/shop/template/' + id,
    method: 'get'
  })
}

// 新增商城运费模板
export function addTemplate(data) {
  return request({
    url: '/shop/template',
    method: 'post',
    data: data
  })
}

// 修改商城运费模板
export function updateTemplate(data) {
  return request({
    url: '/shop/template',
    method: 'put',
    data: data
  })
}

// 删除商城运费模板
export function delTemplate(id) {
  return request({
    url: '/shop/template/' + id,
    method: 'delete'
  })
}

// 导出商城运费模板
export function exportTemplate(query) {
  return request({
    url: '/shop/template/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getTemplateDetailsData(id) {
  return request({
    url:'/shop/template/details/' + id,
    method:'get',
  })
}

//获取地区分级
export function getArea() {
  return request({
    url: '/shop/area/getArea',
    method: 'get'
  })
}
