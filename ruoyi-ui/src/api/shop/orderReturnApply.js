import request from '@/utils/request'

// 查询订单退货申请列表
export function listOrderReturnApply(query) {
  return request({
    url: '/shop/orderReturnApply/list',
    method: 'get',
    params: query
  })
}

// 查询订单退货申请详细
export function getOrderReturnApply(id) {
  return request({
    url: '/shop/orderReturnApply/' + id,
    method: 'get'
  })
}

// 新增订单退货申请
export function addOrderReturnApply(data) {
  return request({
    url: '/shop/orderReturnApply',
    method: 'post',
    data: data
  })
}

// 修改订单退货申请
export function updateOrderReturnApply(data) {
  return request({
    url: '/shop/orderReturnApply',
    method: 'put',
    data: data
  })
}

// 删除订单退货申请
export function delOrderReturnApply(id) {
  return request({
    url: '/shop/orderReturnApply/' + id,
    method: 'delete'
  })
}

// 导出订单退货申请
export function exportOrderReturnApply(query) {
  return request({
    url: '/shop/orderReturnApply/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getOrderReturnApplyDetailsData(id) {
  return request({
    url:'/shop/orderReturnApply/details/' + id,
    method:'get',
  })
}
export function detailsForStockIn(id) {
  return request({
    url:'/shop/orderReturnApply/detailsForStockIn/' + id,
    method:'get',
  })
}



export function updateApplyStatus(id,data) {
  return request({
    url:'/shop/orderReturnApply/update/status/'+id,
    method:'post',
    data:data
  })
}

export function refund(data) {
  return request({
    url:'/shop/orderReturnApply/orderRefund',
    method:'post',
    data:data
  })
}

export function queryRefund(data) {
  return request({
    url:'/shop/orderReturnApply/queryRefund',
    method:'post',
    params:data
  })
}

export function getLogisticsInfo(data) {
  return request({
    url:'/shop/orderReturnApply/getLogisticsInfo',
    method:'post',
    params:data
  })
}

export function saveOfflineSalesRefund(data) {
  return request({
    url:'/shop/orderReturnApply/saveOfflineSalesRefund',
    method:'post',
    params:data
  })
}
