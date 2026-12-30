import request from '@/utils/request'

// 查询改价单列表
export function listChangeProductPrice(query) {
  return request({
    url: '/shop/changeProductPrice/list',
    method: 'get',
    params: query
  })
}

// 查询改价单详细
export function getChangeProductPrice(id) {
  return request({
    url: '/shop/changeProductPrice/' + id,
    method: 'get'
  })
}

// 查询改价单详细(商品改价)
export function getChangePriceDetail(query) {
  return request({
    url: '/shop/changeProductPrice/query',
    method: 'get',
    params:query
  })
}

// 查询改价单记录
export function getChangePriceRecord(query) {
  return request({
    url: `/shop/changeProductPrice/findAll`,
    method: 'get',
    params:query
  })
}

// 新增改价单
export function addChangeProductPrice(data) {
  return request({
    url: '/shop/changeProductPrice',
    method: 'post',
    data: data
  })
}

// 修改改价单
export function updateChangeProductPrice(data) {
  return request({
    url: '/shop/changeProductPrice',
    method: 'put',
    data: data
  })
}

// 删除改价单
export function delChangeProductPrice(id) {
  return request({
    url: '/shop/changeProductPrice/' + id,
    method: 'delete'
  })
}

// 导出改价单
export function exportChangeProductPrice(query) {
  return request({
    url: '/shop/changeProductPrice/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getChangeProductPriceDetailsData(id) {
  return request({
    url: '/shop/changeProductPrice/details/' + id,
    method: 'get'
  })
}


export function getChangeProductModelList(params) {
  return request({
    url:'/shop/product/warehouse/list',
    method:'get',
    params:params
  })
}

// 修改【商品调价单】 审核状态
export function updateChangeProductPriceOrder(params) {
  return request({
    url: '/shop/changeProductPrice/check',
    method: 'get',
    params:params
  })
}

// 导入
export function importChangeProductPrice(data) {
  return request({
    url: '/shop/changeProductPrice/import',
    method: 'post',
    data: data
  })
}



//获取成本价
export function getUnitCost(params) {
  return request({
    url: '/shop/changeProductPrice/getUnitCost',
    method: 'post',
    params:params
  })
}

//获取第三层form表单数据
export function getChangePriceFormData(query) {
  return request({
    url: '/shop/changeProductPrice/changePriceDetails',
    method: 'get',
    params:query
  })
}

export function getSupplierCompareProductList(params) {
  return request({
    url:'/shop/product/supplier/list',
    method:'get',
    params:params
  })
}


export function getSupplierCompareProductDetail(params) {
  return request({
    url:'/shop/product/supplier/productDetail',
    method:'get',
    params:params
  })
}

export function getCombinProductList(params) {
  return request({
    url:'/shop/product/warehouse/productDetail',
    method:'get',
    params:params
  })
}

/**
 * 改价单第二层表格数据导出
 */
export function exportChangeProductPriceDetail(id) {
  return request({
    url:'/shop/changeProductPrice/exportChangeProductPriceDetail/'+id,
    method:'get',
  })
}
