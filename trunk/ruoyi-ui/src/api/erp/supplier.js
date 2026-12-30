import request from '@/utils/request'

// 查询【供应商】列表
export function listSupplier(query) {
  return request({
    url: '/erp/supplier/list',
    method: 'get',
    params: query
  })
}

export function listSupplierForOptions(query) {
  return request({
    url: '/erp/supplier/listForOptions',
    method: 'get',
    params: query
  })
}

// 查询【供应商】详细
export function getSupplier(id) {
  return request({
    url: '/erp/supplier/' + id,
    method: 'get'
  })
}

// 新增【供应商】
export function addSupplier(data) {
  return request({
    url: '/erp/supplier',
    method: 'post',
    data: data
  })
}

// 修改【供应商】
export function updateSupplier(data) {
  return request({
    url: '/erp/supplier',
    method: 'put',
    data: data
  })
}

// 删除【供应商】
export function delSupplier(id) {
  return request({
    url: '/erp/supplier/' + id,
    method: 'delete'
  })
}

// 导出【供应商】
export function exportSupplier(query) {
  return request({
    url: '/erp/supplier/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSupplierDetailsData(id) {
  return request({
    url:'/erp/supplier/details/' + id,
    method:'get',
  })
}
