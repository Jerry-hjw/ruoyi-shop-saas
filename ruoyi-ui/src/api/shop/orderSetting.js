import request from '@/utils/request'
export function getOrderSetting() {
  return request({
    url:'/shop/orderSetting/list/',
    method:'get',
  })
}

export function updateOrderSetting(data) {
  return request({
    url:'/shop/orderSetting',
    method:'put',
    data:data
  })
}
