import request from '@/utils/request'

// 查询订单发票列表
export function listInvoice(query) {
  return request({
    url: '/shop/invoice/list',
    method: 'get',
    params: query
  })
}

// 查询订单发票详细
export function getInvoice(id) {
  return request({
    url: '/shop/invoice/' + id,
    method: 'get'
  })
}

// 新增订单发票
export function addInvoice(data) {
  return request({
    url: '/shop/invoice',
    method: 'post',
    data: data
  })
}

// 修改订单发票
export function updateInvoice(data) {
  return request({
    url: '/shop/invoice',
    method: 'put',
    data: data
  })
}

// 删除订单发票
export function delInvoice(id) {
  return request({
    url: '/shop/invoice/' + id,
    method: 'delete'
  })
}

// 导出订单发票
export function exportInvoice(query) {
  return request({
    url: '/shop/invoice/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getInvoiceDetailsData(id) {
  return request({
    url:'/shop/invoice/details/' + id,
    method:'get',
  })
}
