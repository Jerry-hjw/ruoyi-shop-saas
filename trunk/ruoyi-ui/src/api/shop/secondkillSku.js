import request from '@/utils/request'

// 查询秒杀活动产品系列列表
export function listSecondkillSku(query) {
  return request({
    url: '/shop/secondkillSku/list',
    method: 'get',
    params: query
  })
}

export function searchSecondkillSku(id,seckillTimeId) {
  const data = {'id': id,'seckillTimeId': seckillTimeId};
  return request({
    url: '/shop/secondkillSku/searchSecondkillSku',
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


// 查询秒杀活动产品系列详细
export function getSecondkillSku(id) {
  return request({
    url: '/shop/secondkillSku/' + id,
    method: 'get'
  })
}

// 新增秒杀活动产品系列
export function addSecondkillSku(data) {
  return request({
    url: '/shop/secondkillSku',
    method: 'post',
    data: data
  })
}

export function saveSecondKillSku(data) {
  return request({
    url: '/shop/secondkillSku/saveSecondKillSku',
    method: 'post',
    data: data
  })
}

export function editSecondKillSku(data) {
  return request({
    url: '/shop/secondkillSku/editSecondKillSku',
    method: 'post',
    data: data
  })
}

// 修改秒杀活动产品系列
export function updateSecondkillSku(data) {
  return request({
    url: '/shop/secondkillSku',
    method: 'put',
    data: data
  })
}

// 删除秒杀活动产品系列
export function delSecondkillSku(id) {
  return request({
    url: '/shop/secondkillSku/' + id,
    method: 'delete'
  })
}

// 导出秒杀活动产品系列
export function exportSecondkillSku(query) {
  return request({
    url: '/shop/secondkillSku/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSecondkillSkuDetailsData(id) {
  return request({
    url:'/shop/secondkillSku/details/' + id,
    method:'get',
  })
}

export function searchExistenceSku(query) {
  return request({
    url: '/shop/secondkillSku/searchExistenceSku',
    method: 'get',
    params: query
  })
}

export function searchExistenceWarehouseSecondkillSku(id) {
  const data = {
    id
  }

  return request({
    url: '/shop/secondkillSku/searchExistenceWarehouseSecondkillSku',
    method: 'get',
    params: data
  })
}

export function searchIfHaveSecondkillProduct(productId,seckillTimeId) {
  const data = {
    productId,
    seckillTimeId
  }
  return request({
    url: '/shop/secondkillSku/searchIfHaveSecondkillProduct',
    method: 'get',
    params: data
  })
}

export function searchSecondkillActivityWarehouseSku(id,seckillTimeId,type) {
  const data = {'id': id,'seckillTimeId': seckillTimeId,'type': type};
  return request({
    url: '/shop/secondkillSku/searchSecondkillActivityWarehouseSku',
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

