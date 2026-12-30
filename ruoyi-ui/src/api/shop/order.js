import request from '@/utils/request'
export function fetchList(params) {
  return request({
    url:'/shop/order/list',
    method:'get',
    params:params
  })
}

//获取全部促销员
export function getAllPromoter() {
  return request({
    url: '/shop/shopPromoter/findAll',
    method: 'get',
  })
}

export function companyAll(params) {
  return request({
    url:'/system/company/list',
    method:'get',
    params:params
  })
}

export function companyAllOptoins(params) {
  return request({
    url:'/system/company/listForOptions',
    method:'get',
    params:params
  })
}

export function pushOrder(orderSn) {
  return request({
    url:'/shopCustoms/testpush?order_no=' + orderSn,
    method:'get'
  })
}


export function deliverFetchList(params) {
  return request({
    url:'/shop/order/deliverList',
    method:'get',
    params:params
  })
}

export function updateReceiverInfo(params) {
  return request({
    url:'/shop/order/updateReceiverInfo',
    method:'post',
    params:params
  });
}

export function getdDliverByOrderId(data) {
  return request({
    url:'/shop/order/getdDliverByOrderId',
    method:'post',
    data:data
  })
}


export function overseasFetchList(params) {
  return request({
    url:'/shop/order/overseas',
    method:'get',
    params:params
  })
}

export function getByCompanyId(id) {
  return request({
    url:'/shop/order/getByCompanyId/'+id,
    method:'get',
  })
}

export function warehouseDeliveryReport(params) {
  return request({
    url:'/shop/delivery/export',
    method:'get',
    params:params
  })
}

export function batchDelivery(data) {
  return request({
    url:'/shop/order/batchDelivery',
    method:'post',
    data:data,
  })
}



export function closeOrder(params) {
  return request({
    url:'/shop/order/update/close',
    method:'post',
    params:params
  })
}

export function deleteOrder(params) {
  return request({
    url:'/shop/order/delete',
    method:'post',
    params:params
  })
}

export function deliveryOrder(data) {
  return request({
    url:'/shop/order/update/delivery',
    method:'post',
    data:data
  });
}

export function getOrderDetail(id) {
  return request({
    url:'/shop/order/orderDetail/'+id,
    method:'get'
  });
}
export function getOrderDetailByWarehouseSubId(params) {
  return request({
    url:'/shop/order/orderDetail/',
    method:'get',
    params:params
  });
}


export function updateMoneyInfo(data) {
  return request({
    url:'/shop/order/update/moneyInfo',
    method:'post',
    data:data
  });
}

export function updateOrderNote(params) {
  return request({
    url:'/shop/order/update/note',
    method:'post',
    params:params
  })
}

export function exportOrderByProduct(params) {
  return request({
    url:'/shop/order/export',
    method:'get',
    params:params
  })
}

export function exportOrder(params) {
  return request({
    url:'/shop/order/exportByOrder',
    method:'get',
    params:params
  })
}

export function exportDistributorOrder(params) {
  return request({
    url:'/shop/order/distributor/export',
    method:'get',
    params:params
  })
}

export function uploadReceiptVoucher(data) {
  // console.log("data", data);return;
  return request({
    url: '/shop/order/upload/receiptVoucher',
    method: 'post',
    data: data
  })
}

export function logisticsTracking(data) {
  return request({
    url: '/shop/order/logisticsTracking/'+data,
    method: 'get',
  })
}

export function getDeliveryDetail(id) {
  return request({
    url:'/shop/order/deliveryDetail/'+id,
    method:'get'
  });
}

export function queryOrder(id) {
  return request({
    url:'/shop/order/queryOrder/'+id,
    method:'get'
  });
}
//获取采购记录
export function getOrderRecord(query) {
  return request({
    url:'/shop/order/query',
    method:'get',
    params:query
  });
}


export function orderApplyToCustoms(id) {
  return request({
    url:'/shop/order/orderApplyToCustoms/'+id,
    method:'get'
  });
}

export function queryCustoms(id) {
  return request({
    url:'/shop/order/queryCustoms/'+id,
    method:'get'
  });
}

export function fetchDistributorList(params) {
  return request({
    url:'/shop/order/listDistributor',
    method:'get',
    params:params
  })
}

export function cancelOrder(id) {
  return request({
    url:'/shop/order/cancelOrder/'+id,
    method:'get'
  });
}

export function exportMemberOrder(params) {
  return request({
    url:'/shop/order/member/export',
    method:'get',
    params:params
  })
}

export function exportPdf(id) {
  return request({
    url:'/shop/order/exportPdf/'+id,
    method:'get',
    params:{id : id}
  })
}

// 获取二级分销商下拉框列表
export function getSecDistributorIdList() {
  return request({
    url: '/shop/order/getSecDistributorList',
    method: 'get',
  })
}
  // 检查是否有敏感信息查看权限
  export function getCheckSensitiveInformation() {
    return request({
      url: '/shop/order/checkSensitiveInformation',
      method: 'get',
    })
}
