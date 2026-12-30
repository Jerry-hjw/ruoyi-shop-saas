import request from '@/utils/request'

// 查询優惠券列表
export function listCoupon(query) {
  return request({
    url: '/shop/coupon/list',
    method: 'get',
    params: query
  })
}

// 查询優惠券详细
export function getCoupon(id) {
  return request({
    url: '/shop/coupon/' + id,
    method: 'get'
  })
}

// 新增優惠券
export function addCoupon(data, ids) {
  let params = data;
  params.ids = ids;
  return request({
    url: '/shop/coupon',
    method: 'post',
    data: params
  })
}

// 修改優惠券
export function updateCoupon(data, ids) {
  let params = data;
  params.ids = ids;
  // console.log('params : ', params)
  return request({
    url: '/shop/coupon',
    method: 'put',
    data: params
  })
}

// 审核優惠券
export function auditCoupon(data) {
  return request({
    url: '/shop/coupon/audit',
    method: 'put',
    data: data
  })
}

// 删除優惠券
export function delCoupon(id) {
  return request({
    url: '/shop/coupon/' + id,
    method: 'delete'
  })
}

// 导出優惠券
export function exportCoupon(query) {
  return request({
    url: '/shop/coupon/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getCouponDetailsData(id) {
  return request({
    url: '/shop/coupon/details/' + id,
    method: 'get',
  })
}

// 获優惠券獲取歷史
export function getCouponHistoryList(query) {
  return request({
    url: '/shop/coupon/history/',
    method: 'get',
    params: query
  })
}

// 修改優惠券状态
export function changeCouponStatus(data) {
  return request({
    url: '/shop/coupon/changeCouponStatus',
    method: 'put',
    data: data
  })
}
// 为会员发放优惠券
export function grantExclusiveCoupon(data) {
  return request({
    url: '/shop/coupon/grantExclusiveCoupon',
    method: 'post',
    data: data
  })
}

