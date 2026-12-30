import request from '@/utils/request'

// 查询InventoryWarehouseType列表
export function listInventoryWarehouseType(query) {
  return request({
    url: '/erp/inventoryWarehouseType/list',
    method: 'get',
    params: query
  })
}

// 查询InventoryWarehouseType详细
export function getInventoryWarehouseType(id) {
  return request({
    url: '/erp/inventoryWarehouseType/' + id,
    method: 'get'
  })
}

// 新增InventoryWarehouseType
export function addInventoryWarehouseType(data) {
  return request({
    url: '/erp/inventoryWarehouseType',
    method: 'post',
    data: data
  })
}

// 修改InventoryWarehouseType
export function updateInventoryWarehouseType(data) {
  return request({
    url: '/erp/inventoryWarehouseType',
    method: 'put',
    data: data
  })
}

// 删除InventoryWarehouseType
export function delInventoryWarehouseType(id) {
  return request({
    url: '/erp/inventoryWarehouseType/' + id,
    method: 'delete'
  })
}

// 导出InventoryWarehouseType
export function exportInventoryWarehouseType(query) {
  return request({
    url: '/erp/inventoryWarehouseType/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getInventoryWarehouseTypeDetailsData(id) {
  return request({
    url: '/erp/inventoryWarehouseType/details/' + id,
    method: 'get'
  })
}


// 获取总库存商品列表
export function findProduct(data) {
  return request({
    url: '/erp/inventoryWarehouseType/findProduct',
    method: 'post',
    params : data
  })
}

//获取总库存商详细信息
export function getSinglProduct(data) {
  return request({
    url: '/erp/inventoryWarehouseType/getProductDetail',
    method: 'post',
    params : data
  })
}
