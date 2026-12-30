import request from '@/utils/request'

// 查询秒杀活动产品系列列表
export function listActivitySku(query) {
  return request({
    url: '/shop/activitySku/list',
    method: 'get',
    params: query
  })
}

export function searchActivitySku(id,activityId) {
  const data = {'id': id,'activityId': activityId};
  return request({
    url: '/shop/activitySku/searchActivitySku',
    method: 'get',
    params: data
  })
}

export function searchActivityWarehouseSku(id,activityId,type) {
  const data = {'id': id,'activityId': activityId,'type': type};
  return request({
    url: '/shop/activitySku/searchActivityWarehouseSku',
    method: 'get',
    params: data
  })
}


// 查询秒杀活动产品系列详细
export function getActivitySku(id) {
  return request({
    url: '/shop/activitySku/' + id,
    method: 'get'
  })
}

// 查询秒杀活动产品系列详细
export function getProductDetail(data) {
  return request({
    url: '/shop/activitySku/getProductDetail',
    method: 'get',
    params: data
  })
}

// 新增秒杀活动产品系列
export function addActivitySku(data) {
  return request({
    url: '/shop/activitySku',
    method: 'post',
    data: data
  })
}

export function saveActivitySku(data) {
  return request({
    url: '/shop/activitySku/saveActivitySku',
    method: 'post',
    data: data
  })
}

export function editActivitySku(data) {
  return request({
    url: '/shop/activitySku/editActivitySku',
    method: 'post',
    data: data
  })
}

// 修改秒杀活动产品系列
export function updateActivitySku(data) {
  return request({
    url: '/shop/activitySku',
    method: 'put',
    data: data
  })
}

// 删除秒杀活动产品系列
export function delActivitySku(id) {
  return request({
    url: '/shop/activitySku/' + id,
    method: 'delete'
  })
}

// 导出秒杀活动产品系列
export function exportActivitySku(query) {
  return request({
    url: '/shop/activitySku/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getActivitySkuDetailsData(id) {
  return request({
    url:'/shop/activitySku/details/' + id,
    method:'get',
  })
}

export function searchExistenceSku(query) {
  return request({
    url: '/shop/activitySku/searchExistenceSku',
    method: 'get',
    params: query
  })
}

export function searchExistenceWarehouseSku(id) {
  const data = {
    id
  }

  return request({
    url: '/shop/activitySku/searchExistenceWarehouseSku',
    method: 'get',
    params: data
  })
}

export function searchIfHaveActivityProduct(productId,activityId) {
  const data = {
    productId,
    activityId
  }
  return request({
    url: '/shop/activitySku/searchIfHaveActivityProduct',
    method: 'get',
    params: data
  })
}

export function getWarehouseData(skuId,warehouseType,productId) {
  const data = {
    skuId,
    warehouseType,
    productId
  }
  return request({
    url: 'shop/activitySku/getWarehouseData',
    method: 'get',
    params: data
  })

}

export function searchWarehouseType(productId) {

  const data = {
    productId
  }
  return request({
    url: 'shop/activitySku/searchWarehouseType',
    method: 'get',
    params: data
  })
}

export function fetchList(params) {
  return request({
    url:'/shop/activitySku/getProduct',
    method:'get',
    params:params
  })
}

