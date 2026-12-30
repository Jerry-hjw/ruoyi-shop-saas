import request from '@/utils/request'

// 查询商城税率模板类型列表
export function listRateTemplate(query) {
  return request({
    url: '/shop/rateTemplate/list',
    method: 'get',
    params: query
  })
}

// 查询商城运费模板列表
export function listAllRateTemplate() {
  return request({
    url: '/shop/rateTemplate/listAll',
    method: 'get',
  })
}

// 查询商城税率模板类型详细
export function getRateTemplate(id) {
  return request({
    url: '/shop/rateTemplate/' + id,
    method: 'get'
  })
}

// 新增商城税率模板类型
export function addRateTemplate(data) {
  return request({
    url: '/shop/rateTemplate',
    method: 'post',
    data: data
  })
}

// 修改商城税率模板类型
export function updateRateTemplate(data) {
  return request({
    url: '/shop/rateTemplate',
    method: 'put',
    data: data
  })
}

// 删除商城税率模板类型
export function delRateTemplate(id) {
  return request({
    url: '/shop/rateTemplate/' + id,
    method: 'delete'
  })
}

// 导出商城税率模板类型
export function exportRateTemplate(query) {
  return request({
    url: '/shop/rateTemplate/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getRateTemplateDetailsData(id) {
  return request({
    url:'/shop/rateTemplate/details/' + id,
    method:'get',
  })
}
