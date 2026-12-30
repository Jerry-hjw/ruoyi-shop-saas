import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listProducts(query) {
  return request({
    url: '/erp/warehouseProducts/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getProducts(id) {
  return request({
    url: '/erp/warehouseProducts/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addProducts(data) {
  return request({
    url: '/erp/warehouseProducts',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateProducts(data) {
  return request({
    url: '/erp/warehouseProducts',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delProducts(id) {
  return request({
    url: '/erp/warehouseProducts/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportProducts(query) {
  return request({
    url: '/erp/warehouseProducts/export',
    method: 'get',
    params: query
  })
}
// 导入货物号
export function importItemNo(data) {
  return request({
    url: '/erp/warehouseProducts/importItemNo',
    method: 'post',
    data: data
  })
}

//获取详情数据
export function getProductsDetailsData(id) {
  return request({
    url:'/erp/warehouseProducts/' + id,
    method:'get',
  })
}

// 重打标签
export function retypeRfid(data) {
  return request({
    url: '/erp/warehouseProducts/retypeRfid',
    method: 'post',
    data: data
  })
}

// 查询【请填写功能名称】列表
export function productCountBySubWarehouse(query) {
  return request({
    url: '/erp/warehouseProducts/productCountBySubWarehouse',
    method: 'get',
    params: query
  })
}
