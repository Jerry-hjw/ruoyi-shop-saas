import request from '@/utils/request'

// 查询订单退货申请列表
export function fetchList() {
  return request({
    url: '/shop/address/list',
    method: 'get',
  })
}
