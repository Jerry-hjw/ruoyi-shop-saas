import request from '@/utils/request'

// 查询库存列表
export function listInventory(query) {
  return request({
    url: '/erp/warehouseSubInventory/list',
    method: 'get',
    params: query
  })
}

// 查询库存详细
export function getInventory(id) {
  return request({
    url: '/erp/warehouseSubInventory/' + id,
    method: 'get'
  })
}



// 修改库存
export function updateInventory(data) {
  return request({
    url: '/erp/warehouseSubInventory',
    method: 'put',
    data: data
  })
}

// 导出库存
export function exportInventory(query) {
  return request({
    url: '/erp/warehouseSubInventory/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getInventoryDetailsData(id) {
  return request({
    url: '/erp/warehouseSubInventory/details/' + id,
    method: 'get'
  })
}


//分配销售库存
export function saveSalesInventory(data) {
  return request({
    url: '/erp/warehouseSubInventory/saveSalesInventory',
    method: 'post',
    params: data
  })
}

