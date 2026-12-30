import request from '@/utils/request'

// 查询资金池：存款/提现單列表
export function listAdjust(query) {
  return request({
    url: '/erp/capitalDW/list',
    method: 'get',
    params: query
  })
}

// 查询资金池：存款/提现單详细
export function getAdjust(id) {
  return request({
    url: '/erp/capitalDW/' + id,
    method: 'get'
  })
}

// 新增资金池：存款/提现單
export function addAdjust(data) {
  return request({
    url: '/erp/capitalDW',
    method: 'post',
    data: data
  })
}

// 修改资金池：存款/提现單
export function updateAdjust(data) {
  return request({
    url: '/erp/capitalDW',
    method: 'put',
    data: data
  })
}

// 删除资金池：存款/提现單
export function delAdjust(id) {
  return request({
    url: '/erp/capitalDW/' + id,
    method: 'delete'
  })
}

// 导出资金池：存款/提现單
export function exportAdjust(query) {
  return request({
    url: '/erp/capitalDW/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAdjustDetailsData(id) {
  return request({
    url: '/erp/capitalDW/details/' + id,
    method: 'get',
  })
}

  //审批
  export function doApprove(data) {
    return request({
      url:'/erp/capitalDW/approve',
      method:'put',
      data:data
    })
}
///erp/capitalDW/upload
export function doUpload(data) {
  return request({
    url:'/erp/capitalDW/upload',
    method:'put',
    data:data
  })
}

//审核 （老板审核）
export function doAuditor(data) {
  return request({
    url:'/erp/capitalDW/auditor',
    method:'put',
    data:data
  })
}


//中止
export function doCancel(data) {
  return request({
    url:'/erp/capitalDW/cancel',
    method:'put',
    data:data
  })
}
