import request from '@/utils/request'// 获取改价百分比

//获取改价百分比
export function getProductPricePercentage() {
  return request({
    url: '/shop/percentage/getOne',
    method: 'get',
  })
}

//新增改价百分比
export function addProductPricePercentage(data) {
  return request({
    url: '/shop/percentage/add',
    method: 'post',
    data:data
  })
}
