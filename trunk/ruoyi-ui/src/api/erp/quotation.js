import request from '@/utils/request'

// 查询【报价单】列表
export function queryList(query) {
  return request({
    url: '/erp/quotation/list',
    method: 'get',
    params: query
  })
}

//查询报价单详情
export function queryDetail(id) {
  return request({
    url: '/erp/quotation/' + id,
    method: 'get'
  })
}

//新增报价单
export function addQuotation(data) {
  return request({
    url: '/erp/quotation/add',
    method: 'post',
    data: data
  })
}

//市场调查
export function queryQuotaiton(query) {
  return request({
    url:'/erp/quotation/query',
    method:'get',
    params:query
  })
}
// 删除【采购单】
export function delQuotation(id) {
  return request({
    url: '/erp/quotation/' + id,
    method: 'delete'
  })
}

//审批报价单
export function approveQuotation(data) {
  return request({
    url: '/erp/quotation/approve',
    method: 'put',
    data: data
  })
}
