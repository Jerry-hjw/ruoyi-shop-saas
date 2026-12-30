import request from '@/utils/request'

//
export function setOrderWarehouse(query) {
  return request({
    url: '/shop/common/setOrderWarehouse',
    method: 'get',
    params: query
  })
}

export function setSaleStock(query) {
  return request({
    url: '/shop/common/setSaleStock',
    method: 'get',
    params: query
  })
}

