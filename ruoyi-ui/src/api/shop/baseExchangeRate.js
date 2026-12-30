import request from '@/utils/request'
export function getList() {
  return request({
    url:'/shop/ShopBaseExchangeRate/list',
    method:'get',
  })
}

// /shop/ShopBaseExchangeRate/getRate/{{targetCurrency}}
export function getRate(param) {
  return request({
    url:'/shop/ShopBaseExchangeRate/getRate/'+param,
    method:'get',
  })
}

