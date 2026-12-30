import request from '@/utils/request'

// 查询退货原因列表
export function listOrderReturnReason(query) {
  return request({
    url: '/shop/orderReturnReason/list',
    method: 'get',
    params: query
  })
}

// 查询退货原因详细
export function getOrderReturnReason(id) {
  return request({
    url: '/shop/orderReturnReason/' + id,
    method: 'get'
  })
}

// 新增退货原因
export function addOrderReturnReason(data) {
  return request({
    url: '/shop/orderReturnReason',
    method: 'post',
    data: data
  })
}

// 修改退货原因
export function updateOrderReturnReason(data) {
  return request({
    url: '/shop/orderReturnReason',
    method: 'put',
    data: data
  })
}

// 删除退货原因
export function delOrderReturnReason(id) {
  return request({
    url: '/shop/orderReturnReason/' + id,
    method: 'delete'
  })
}

// 导出退货原因
export function exportOrderReturnReason(query) {
  return request({
    url: '/shop/orderReturnReason/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getOrderReturnReasonDetailsData(id) {
  return request({
    url:'/shop/orderReturnReason/details/' + id,
    method:'get',
  })
}
