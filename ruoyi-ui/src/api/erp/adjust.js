import request from '@/utils/request'

// 查询调节单列表
export function listAdjust(query) {
  return request({
    url: '/erp/adjust/list',
    method: 'get',
    params: query
  })
}

// 查询调节单列表
export function addStockAdjust(query) {
  return request({
    url: '/erp/adjust/addStockAdjust',
    method: 'post',
    params: query
  })
}


// 查询调节单列表
export function updateByStockAdjust(query) {
  return request({
    url: '/erp/adjust/updateByStockAdjust',
    method: 'post',
    params: query
  })
}

//同意调节并入库
export function addStorage(query) {
  return request({
    url: '/erp/adjust/addStorage',
    method: 'post',
    params: query
  })
}

//拒绝
export function rejectStockIn(query) {
  return request({
    url: '/erp/adjust/rejectStockIn',
    method: 'post',
    params: query
  })
}






// 查询调节单详细
export function getAdjust(id) {
  return request({
    url: '/erp/adjust/' + id,
    method: 'get'
  })
}

// 新增调节单
export function addAdjust(data) {
  return request({
    url: '/erp/adjust',
    method: 'post',
    data: data
  })
}

// 修改调节单
export function updateAdjust(data) {
  return request({
    url: '/erp/adjust',
    method: 'put',
    data: data
  })
}

// 删除调节单
export function delAdjust(id) {
  return request({
    url: '/erp/adjust/' + id,
    method: 'delete'
  })
}

// 导出调节单
export function exportAdjust(query) {
  return request({
    url: '/erp/adjust/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAdjustDetailsData(id) {
  return request({
    url:'/erp/adjust/details/' + id,
    method:'get',
  })
}

//取消已审核的调节单
export function cancel(id) {
  return request({
    url:'/erp/adjust/cancel/' + id,
    method:'put',
  })
}
