import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listSettle(query) {
  return request({
    url: '/erp/settle/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getSettle(id) {
  return request({
    url: '/erp/settle/' + id,
    method: 'get'
  })
}

export function getSupplierSettleMonthSelect() {
  return request({
    url: '/erp/settle/getSupplierSettleMonthSelect',
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addSettle(data) {
  return request({
    url: '/erp/settle',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateSettle(data) {
  return request({
    url: '/erp/settle',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delSettle(id) {
  return request({
    url: '/erp/settle/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportBySettleMonth(query) {
  return request({
    url: '/erp/settle/exportBySettleMonth',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSettleDetailsData(id) {
  return request({
    url: '/erp/settle/details/' + id,
    method: 'get'
  })
}

// ----------------------------------- 详情
export function listSettleDetails(query) {
  return request({
    url: '/erp/settle/detail/list',
    method: 'get',
    params: query
  })
}

export function approve(query) {
  return request({
    url: '/erp/settle/approve',
    method: 'get',
    params: query
  })
}

export function reSettle(query) {
  return request({
    url: '/erp/settle/reSettle',
    method: 'get',
    params: query
  })
}

export function exportSettleDetail(query) {
  return request({
    url: '/erp/settle/detail/export',
    method: 'get',
    params: query
  })
}

export function downloadFile(query) {
  return request({
    url: '/erp/settle/downloadFile',
    method: 'get',
    params: query
  })
}
