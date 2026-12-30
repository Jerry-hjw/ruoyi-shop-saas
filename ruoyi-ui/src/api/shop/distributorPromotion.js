import request from '@/utils/request'

// 查询【分销商促销】列表
export function listPromotion(query) {
  return request({
    url: '/shop/distributorPromotion/list',
    method: 'get',
    params: query
  })
}

// 查询【分销商促销】详细
export function getPromotion(id) {
  return request({
    url: '/shop/distributorPromotion/' + id,
    method: 'get'
  })
}

// 新增【分销商促销】
export function addPromotion(data) {
  return request({
    url: '/shop/distributorPromotion',
    method: 'post',
    data: data
  })
}

// 修改【分销商促销】
export function updatePromotion(data) {
  return request({
    url: '/shop/distributorPromotion',
    method: 'put',
    data: data
  })
}

// 删除【分销商促销】
export function delPromotion(id) {
  return request({
    url: '/shop/distributorPromotion/' + id,
    method: 'delete'
  })
}

// 导出【分销商促销】
export function exportPromotion(query) {
  return request({
    url: '/shop/distributorPromotion/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getPromotionDetailsData(id) {
  return request({
    url:'/shop/distributorPromotion/details/' + id,
    method:'get',
  })
}

// 审批【分销商促销】
export function audit(data) {
  return request({
    url: '/shop/distributorPromotion/audit',
    method: 'put',
    data: data
  })
}

// 停用【分销商促销】
export function deactivate(id) {
  return request({
    url: '/shop/distributorPromotion/deactivate/' + id,
    method: 'get'
  })
}

// 获取商品价格
export function getProductPrice(query) {
  return request({
    url: '/shop/distributorPromotion/getProductPrice',
    method: 'get',
    params:query
  })
}
