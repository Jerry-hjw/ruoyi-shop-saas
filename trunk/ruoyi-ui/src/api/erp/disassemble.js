import request from '@/utils/request'

// 查询复合商品拆装单列表
export function listDisassemble(query) {
  return request({
    url: '/erp/disassemble/list',
    method: 'get',
    params: query
  })
}

// 查询复合商品拆装单详细
export function getDisassemble(id) {
  return request({
    url: '/erp/disassemble/' + id,
    method: 'get'
  })
}

// 新增复合商品拆装单
export function addDisassemble(data) {
  return request({
    url: '/erp/disassemble',
    method: 'post',
    data: data
  })
}

// 修改复合商品拆装单
export function updateDisassemble(data) {
  return request({
    url: '/erp/disassemble',
    method: 'put',
    data: data
  })
}

// 删除复合商品拆装单
export function delDisassemble(id) {
  return request({
    url: '/erp/disassemble/' + id,
    method: 'delete'
  })
}

// 导出复合商品拆装单
export function exportDisassemble(query) {
  return request({
    url: '/erp/disassemble/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getDisassembleDetailsData(id) {
  return request({
    url: '/erp/disassemble/details/' + id,
    method: 'get'
  })
}

// 查询复合商品LIST
export function listCompositeProduct(query) {
  return request({
    url: '/erp/disassemble/listCompositeProduct',
    method: 'get',
    params: query
  })
}

// 【审批】复合商品拆装单
export function approveDisassemble(data) {
  return request({
    url: '/erp/disassemble/approve',
    method: 'post',
    data: data
  })
}

//获取拆装单品详情
export function getDisassembleDetail(id) {
  return request({
    url: '/erp/disassemble/getDisassembleDetail/' + id,
    method: 'get'
  })
}
