import request from '@/utils/request'

// 查询商城產品品牌列表
export function listBrand(query) {
  return request({
    url: '/shop/brand/list',
    method: 'get',
    params: query
  })
}

export function listByCategoryId(query) {
  return request({
    url: '/shop/brand/listByCategoryId',
    method: 'get',
    params: query
  })
}

// 查询商城產品品牌列表
export function listRecommendBrand(query) {
  return request({
    url: '/shop/brand/recommend',
    method: 'get',
    params: query
  })
}

// 查询商城產品品牌详细
export function getBrand(id) {
  return request({
    url: '/shop/brand/' + id,
    method: 'get'
  })
}

// 新增商城產品品牌
export function addBrand(data) {
  return request({
    url: '/shop/brand',
    method: 'post',
    data: data
  })
}

// 修改商城產品品牌
export function updateBrand(data) {
  return request({
    url: '/shop/brand',
    method: 'put',
    data: data
  })
}

// 删除商城產品品牌
export function delBrand(id) {
  return request({
    url: '/shop/brand/' + id,
    method: 'delete'
  })
}

// 导出商城產品品牌
export function exportBrand(query) {
  return request({
    url: '/shop/brand/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getBrandDetailsData(id) {
  return request({
    url:'/shop/brand/details/' + id,
    method:'get',
  })
}
