import request from '@/utils/request'

// 查询库存列表
export function listInventory(query) {
  return request({
    url: '/erp/inventory/list',
    method: 'get',
    params: query
  })
}

// 未销售商品库存
export function unSaleList(query) {
  return request({
    url: '/erp/inventory/unSaleList',
    method: 'get',
    params: query
  })
}

// 查询库存详细
export function getInventory(id) {
  return request({
    url: '/erp/inventory/' + id,
    method: 'get'
  })
}

// 新增库存
export function addInventory(data) {
  return request({
    url: '/erp/inventory',
    method: 'post',
    data: data
  })
}

// 修改库存
export function updateInventory(data) {
  return request({
    url: '/erp/inventory',
    method: 'put',
    data: data
  })
}

// 删除库存
export function delInventory(id) {
  return request({
    url: '/erp/inventory/' + id,
    method: 'delete'
  })
}

// 导出库存
export function exportInventory(query) {
  return request({
    url: '/erp/inventory/export',
    method: 'get',
    params: query
  })
}

// 未销售商品库存  导出库存
export function exportUnSaleInventory(query) {
  return request({
    url: '/erp/inventory/unSaleExport',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getInventoryDetailsData(id) {
  return request({
    url: '/erp/inventory/details/' + id,
    method: 'get'
  })
}

// 获取省份列表
export function getUnitList() {
  return request({
    url: '/erp/area/listProvince',
    method: 'get'
  })
}

//分配销售库存
export function saveSalesInventory(data) {
  return request({
    url: '/erp/inventory/saveSalesInventory',
    method: 'post',
    params: data
  })
}

