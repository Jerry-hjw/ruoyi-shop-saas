import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listConstitute(query) {
  return request({
    url: '/erp/constitute/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getConstitute(id) {
  return request({
    url: '/erp/constitute/' + id,
    method: 'get'
  })
}

// 查询商品套装列表
export function getByProductCombinList(query) {
  return request({
    url: '/erp/constitute/getByProductCombin',
    method: 'get',
    params: query
  })
}

// 查询商品库存套装列表
export function getProductCombinByWarehouseId(query) {
  return request({
    url: '/erp/constitute/getProductCombinByWarehouseId',
    method: 'get',
    params: query
  })
}



// 查询商品套装详细列表
export function getByProductDatailCombin(query) {
  return request({
    url: '/erp/constitute/getByProductDatailCombin',
    method: 'get',
    params: query
  })
}



// 新增【组装】
export function addCombin(data) {
  return request({
    url: '/erp/constitute/addCombin',
    method: 'post',
    params: data
  })
}

// 新增【组装】
export function reject(query) {
  return request({
    url: '/erp/constitute/reject',
    method: 'post',
    params: query
  })
}
// 修改【组装】
export function updateCombin(query) {
  return request({
    url: '/erp/constitute/updateCombin',
    method: 'post',
    params: query
  })
}

// 修改【组装】
export function approval(query) {
  return request({
    url: '/erp/constitute/approval',
    method: 'post',
    params: query
  })
}

// 审批【拆装】
export function destuffingApproval(query) {
  return request({
    url: '/erp/constitute/destuffingApproval',
    method: 'post',
    params: query
  })
}




// 查询【组装】
export function getConstituteDetail(query) {
  return request({
    url: '/erp/constitute/getConstituteDetail',
    method: 'get',
    params: query
  })
}

export function getChangeConstituteDetail(query) {
  return request({
    url: '/erp/constitute/getChangeConstituteDetail',
    method: 'get',
    params: query
  })
}


// 新增【请填写功能名称】
export function addConstitute(data) {
  return request({
    url: '/erp/constitute',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateConstitute(data) {
  return request({
    url: '/erp/constitute',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delConstitute(id) {
  return request({
    url: '/erp/constitute/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportConstitute(query) {
  return request({
    url: '/erp/constitute/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getConstituteDetailsData(id) {
  return request({
    url:'/erp/constitute/details/' + id,
    method:'get',
  })
}

// 获取组装单的RFID 列表
export function getConstituteRfidList(query) {
  return request({
    url: '/erp/constitute/rfidList',
    method: 'get',
    params: query
  })
}
