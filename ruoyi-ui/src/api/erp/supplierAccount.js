import request from '@/utils/request'

// 查询【供应商账户】列表
export function listAccount(query) {
  return request({
    url: '/erp/supplierAccount/list',
    method: 'get',
    params: query
  })
}

// 查询【供应商账户】详细
export function getAccount(id) {
  return request({
    url: '/erp/supplierAccount/' + id,
    method: 'get'
  })
}

// 新增【供应商账户】
export function addAccount(data) {
  return request({
    url: '/erp/supplierAccount',
    method: 'post',
    data: data
  })
}

// 修改【供应商账户】
export function updateAccount(data) {
  return request({
    url: '/erp/supplierAccount',
    method: 'put',
    data: data
  })
}

// 删除【供应商账户】
export function delAccount(id) {
  return request({
    url: '/erp/supplierAccount/' + id,
    method: 'delete'
  })
}

// 导出【供应商账户】
export function exportAccount(query) {
  return request({
    url: '/erp/supplierAccount/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAccountDetailsData(id) {
  return request({
    url:'/erp/supplierAccount/details/' + id,
    method:'get',
  })
}
