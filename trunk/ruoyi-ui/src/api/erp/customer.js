import request from '@/utils/request'

// 查询【客户】列表
export function listCustomer(query) {
  return request({
    url: '/erp/customer/list',
    method: 'get',
    params: query
  })
}

// 查询【客户】详细
export function getCustomer(id) {
  return request({
    url: '/erp/customer/' + id,
    method: 'get'
  })
}

// 新增【客户】
export function addCustomer(data) {
  return request({
    url: '/erp/customer',
    method: 'post',
    data: data
  })
}

// 修改【客户】
export function updateCustomer(data) {
  return request({
    url: '/erp/customer',
    method: 'put',
    data: data
  })
}

// 删除【客户】
export function delCustomer(id) {
  return request({
    url: '/erp/customer/' + id,
    method: 'delete'
  })
}

// 导出【客户】
export function exportCustomer(query) {
  return request({
    url: '/erp/customer/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCustomerDetailsData(id) {
  return request({
    url:'/erp/customer/details/' + id,
    method:'get',
  })
}
