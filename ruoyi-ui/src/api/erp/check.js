import request from '@/utils/request'

// 查询盘点单列表
export function listCheck(query) {
  return request({
    url: '/erp/check/list',
    method: 'get',
    params: query
  })
}

// 查询盘点单详细
// export function getCheck(id) {
//   return request({
//     url: '/erp/check/' + id,
//     method: 'get'
//   })
// }

// 查询盘点单详情列表
export function getCheck(query) {
  return request({
    url: '/erp/check/getCheckDetailModelByCheckId',
    method: 'get',
    params: query
  })
}

// 查询是否还有未盘点
export function checkComplete(id) {
  return request({
    url: '/erp/check/checkComplete/' + id,
    method: 'get'
  })
}

// 获取盘点数量
export function getCheckQuantity(id) {
  return request({
    url: '/erp/check/getCheckQuantity/' + id,
    method: 'get'
  })
}

export function getDetailAllList(id) {
  return request({
    url:'/erp/check/getDetailAllList/' + id,
    method:'get',
  })
}

// 刷新盘点库存
export function refresh(query) {
  return request({
    url: '/erp/check/refresh',
    method: 'post',
    params: query
  })
}

// 审批盘点库存
export function approval(query) {
  return request({
    url: '/erp/check/approval',
    method: 'post',
    params: query
  })
}

// 拒绝
export function refuse(query) {
  return request({
    url: '/erp/check/refuse',
    method: 'post',
    params: query
  })
}





// 保存盘点单
export function preservation(query) {
  return request({
    url: '/erp/check/preservation',
    method: 'post',
    params: query
  })
}




// 查询盘点单详细
// export function getCheck(id) {
//   return request({
//     url: '/erp/check/getCheckDetailModelByCheckId/' + id,
//     method: 'get'
//   })
// }


// 创建盘点单
export function addCheck(query) {
  return request({
    url: '/erp/check/addCheck',
    method: 'post',
    params: query
  })
}


// 新增盘点单
// export function addCheck(data) {
//   return request({
//     url: '/system/check',
//     method: 'post',
//     data: data
//   })
// }

// 修改盘点单
export function updateCheck(data) {
  return request({
    url: '/system/check',
    method: 'put',
    data: data
  })
}

// 删除盘点单
export function delCheck(id) {
  return request({
    url: '/erp/check/' + id,
    method: 'delete'
  })
}

// 导出盘点单
export function exportCheck(query) {
  return request({
    url: '/erp/check/export',
    method: 'get',
    params: query
  })
}
//导出一张盘点单明细
export function exportCheckDetail(query) {
  return request({
    url: '/erp/check/exportDetail',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCheckDetailsData(id) {
  return request({
    url:'/erp/check/details/' + id,
    method:'get',
  })
}
