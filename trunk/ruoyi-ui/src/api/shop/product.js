import request from '@/utils/request'
export function fetchList(params) {
  return request({
    url:'/shop/product/list',
    method:'get',
    params:params
  })
}

export function fetchSearch(params) {
  return request({
    url:'/shop/product/search',
    method:'get',
    params:params
  })
}

export function fetchSimpleList(params) {
  return request({
    url:'/shop/product/simpleList',
    method:'get',
    params:params
  })
}

export function updateDeleteStatus(params) {
  return request({
    url:'/shop/product/update/deleteStatus',
    method:'post',
    params:params
  })
}

export function updateProductCode(params) {
  return request({
    url:'/shop/product/update/rebuildProductCode',
    method:'post',
    params:params
  })
}

export function updateNewStatus(params) {
  return request({
    url:'/shop/product/update/newStatus',
    method:'post',
    params:params
  })
}

export function updateRecommendStatus(params) {
  return request({
    url:'/shop/product/update/recommendStatus',
    method:'post',
    params:params
  })
}

export function updatePublishStatus(params) {
  return request({
    url:'/shop/product/update/publishStatus',
    method:'post',
    params:params
  })
}

export function createProduct(data) {
  return request({
    url:'/shop/product/create',
    method:'post',
    data:data
  })
}

export function updateProduct(id,data) {
  return request({
    url:'/shop/product/update/'+id,
    method:'post',
    data:data
  })
}

export function getProduct(id) {
  return request({
    url:'/shop/product/updateInfo/'+id,
    method:'get',
  })
}

export function getProductCombinRemovable(params) {
  return request({
    url:'/shop/shopProductCombinRemovable/updateInfo',
    method:'get',
    params: params
  })
}

/**
 *
 * @param params
 * @param warehouseType 0保税 1国内 2海外
 * @returns {AxiosPromise}
 */
export function getProductStockWarnList(params, warehouseType) {
  return request({
    url: '/shop/product/stock/warn/' + warehouseType,
    method: 'get',
    params: params
  })
}

export function getProductInventoryWarnList(params) {
  return request({
    url: '/shop/product/inventory/warn',
    method: 'get',
    params: params
  })
}

export function getWarehouseTypeList() {
  return request({
    url:'/shop/product/getWarehouseTypeList',
    method:'get'
  })
}

export function exportProduct(query) {
  return request({
    url: '/shop/product/exportProduct',
    method: 'get',
    params: query
  })
}
export function getProductAlcoholStatus(query) {
  return request({
    url: '/shop/product/getProductAlcoholStatus',
    method: 'get',
    params: query
  })
}

export function productList(query) {
  return request({
    url:'/shop/productAssociation/productList',
    method:'get',
    params: query
  })
}
