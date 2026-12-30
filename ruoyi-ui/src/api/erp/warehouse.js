import request from '@/utils/request'

// 查询仓库列表
export function listWarehouse(query) {
  return request({
    url: '/erp/warehouse/listForOptions',
    method: 'get',
    params: query
  })
}

// 查询仓库详细
export function getWarehouse(id) {
  return request({
    url: '/erp/warehouse/' + id,
    method: 'get'
  })
}

//查询平台列表
export function listPlatform(query) {
  return request({
    url: '/erp/warehouse/getPlatformList',
    method: 'get',
    params: query
  })
}

// 查询提货地区
export function listTakeArea(query) {
  return request({
    url: '/erp/warehouse/takeAreaList',
    method: 'get',
    params: query
  })
}

// 保存提货地区
export function saveTakeArea(data) {
  return request({
    url: '/erp/warehouse/saveTakeArea',
    method: 'post',
    data: data
  })
}
export function getTakeAreaByWarehouseId(id) {
  return request({
    url: '/erp/warehouse/getTakeAreaByWarehouseId/' + id,
    method: 'get'
  })
}



// 新增仓库
export function addWarehouse(data) {
  return request({
    url: '/erp/warehouse',
    method: 'post',
    data: data
  })
}

// 修改仓库
export function updateWarehouse(data) {
  return request({
    url: '/erp/warehouse',
    method: 'put',
    data: data
  })
}

// 删除仓库
export function delWarehouse(id) {
  return request({
    url: '/erp/warehouse/' + id,
    method: 'delete'
  })
}

// 导出仓库
export function exportWarehouse(query) {
  return request({
    url: '/erp/warehouse/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getWarehouseDetailsData(id) {
  return request({
    url: '/erp/warehouse/details/' + id,
    method: 'get'
  })
}

// 获取省份列表
export function getProvinceList() {
  return request({
    url: '/erp/area/listProvince',
    method: 'get'
  })
}

// 获取所有UNIT记录
export function listAllWarehouse() {
  return request({
    url: '/erp/warehouse/listAllWarehouse',
    method: 'get'
  })
}

// 获取所有UNIT记录
export function getWarehouseArea(id) {
  return request({
    url: '/erp/warehouse/getWarehouseArea/' + id,
    method: 'post'
  })
}

// 获取所有UNIT记录
export function saveWarehouseArea(data) {
  return request({
    url: '/erp/warehouse/saveWarehouseArea',
    method: 'post',
    data: data
  })
}

// 获取未被仓库绑定的地区
export function listUnuseArea(data) {
  return request({
    url: '/erp/area/listUnuseArea/' + data.level + '/' + data.warehouseType,
    method: 'post'
  })
}


// 检查是否有权限查看成本价
export function checkShowCostPrice() {
  return request({
    url: '/erp/warehouse/checkShowCostPrice',
    method: 'get'
  })
}

// 检查是否有权限查看未销售库存商品成本价
export function checkShowCostPrice4UnSale() {
  return request({
    url: '/erp/warehouse/checkShowCostPrice4UnSale',
    method: 'get'
  })
}
