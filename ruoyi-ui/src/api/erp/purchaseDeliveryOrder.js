import request from '@/utils/request'

// 查询【采购送货单】列表
export function findList(query) {
  return request({
    url: '/erp/purchaseDeliveryOrder/list',
    method: 'get',
    params: query
  })
}

// 新增【采购送货单】
export function addPurchaseDeliveryOrder(data) {
  return request({
    url: '/erp/purchaseDeliveryOrder',
    method: 'post',
    data: data
  })
}

// 查看【采购送货单】详细
export function getPurchaseDeliveryOrderDetail(id) {
  return request({
    url: `/erp/purchaseDeliveryOrder/details/${id}`,
    method: 'get'
  })
}

// 删除【采购送货单】
export function deletePurchaseDeliveryOrderById(id) {
  return request({
    url: `/erp/purchaseDeliveryOrder/${id}`,
    method: 'delete'
  })
}

// 审核【采购送货单】
export function approvePurchaseDeliveryOrder(query) {
  return request({
    url: `/erp/purchaseDeliveryOrder/approve`,
    method: 'post',
    data:query
  })
}
//取消已审核的采购送货单
export function cancelDeliver(id) {
  return request({
    url:'/erp/purchaseDeliveryOrder/cancel/' + id,
    method:'put',
  })
}
