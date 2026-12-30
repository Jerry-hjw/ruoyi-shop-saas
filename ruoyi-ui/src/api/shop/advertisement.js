import request from '@/utils/request'

// 查询商城广告列表
export function listAdvertisement(query) {
  return request({
    url: '/shop/advertisement/list',
    method: 'get',
    params: query
  })
}

// 查询商城广告详细
export function getAdvertisement(id) {
  return request({
    url: '/shop/advertisement/' + id,
    method: 'get'
  })
}

// 新增商城广告
export function addAdvertisement(data) {
  return request({
    url: '/shop/advertisement',
    method: 'post',
    data: data
  })
}

// 修改商城广告
export function updateAdvertisement(data) {
  return request({
    url: '/shop/advertisement',
    method: 'put',
    data: data
  })
}

// 修改商城状态
export function updateStatus(data) {
  return request({
    url: '/shop/advertisement/updateStatus',
    method: 'get',
    params: data
  })
}

// 删除商城广告
export function delAdvertisement(id) {
  return request({
    url: '/shop/advertisement/' + id,
    method: 'delete'
  })
}

// 导出商城广告
export function exportAdvertisement(query) {
  return request({
    url: '/shop/advertisement/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAdvertisementDetailsData(id) {
  return request({
    url:'/shop/advertisement/details/' + id,
    method:'get',
  })
}

// 查询品牌分类列表
export function getShopBrand() {
  return request({
    url: '/shop/advertisement/getShopBrand',
    method: 'get',
  })
}

// 查询商品分类列表
export function getAdvertisementTrees() {
  return request({
    url: '/shop/advertisement/getAdvertisement',
    method: 'get',
  })
}
