import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listWarehouseSub(query) {
  return request({
    url: '/erp/warehouseSub/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】列表
export function listWarehouseSubModel(query) {
  return request({
    url: '/erp/warehouseSub/selectModelList',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getWarehouseSub(id) {
  return request({
    url: '/erp/warehouseSub/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addWarehouseSub(data) {
  return request({
    url: '/erp/warehouseSub',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateWarehouseSub(data) {
  return request({
    url: '/erp/warehouseSub',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delWarehouseSub(id) {
  return request({
    url: '/erp/warehouseSub/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportWarehouseSub(query) {
  return request({
    url: '/erp/warehouseSub/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getWarehouseSubDetailsData(id) {
  return request({
    url:'/erp/warehouseSub/details/' + id,
    method:'get',
  })
}
