import request from '@/utils/request'

// 查询人气推荐商品列表
export function listProduct(query) {
  return request({
    url: '/recommend/product/list',
    method: 'get',
    params: query
  })
}

//查询选择商品列表
export function fetchProductList(param) {
  return request({
    url: '/recommend/product/selseList',
    method: 'get',
    params: param
  })
}


// 查询人气推荐商品详细
export function getProduct(id) {
  return request({
    url: '/recommend/product/' + id,
    method: 'get'
  })
}

// 新增人气推荐商品
export function addProduct(data) {
  return request({
    url: '/recommend/product',
    method: 'post',
    data: data
  })
}

// 修改人气推荐商品
export function updateProduct(data) {
  return request({
    url: '/recommend/product',
    method: 'put',
    data: data
  })
}


// 批量修改人气推荐商品
export function updateProducts(val,ids) {
  return request({
    url: '/recommend/product/'+val+"/"+ids,
    method: 'get',
  })
}

//批量插入人气推荐商品
export function createProduct(data) {
  return request({
    url: '/recommend/product/createProduct',
    method: 'post',
    data: data
  })
}

// 删除人气推荐商品
export function delProduct(id) {
  return request({
    url: '/recommend/product/' + id,
    method: 'delete'
  })
}

// 导出人气推荐商品
export function exportProduct(query) {
  return request({
    url: '/recommend/product/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getProductDetailsData(id) {
  return request({
    url:'/recommend/product/details/' + id,
    method:'get',
  })
}

export function searchWarehouseType(productId) {

  const data = {
    productId
  }
  return request({
    url: '/recommend/product/get/warehouseType',
    method: 'get',
    params: data
  })
}
