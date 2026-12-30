import request from '@/utils/request'

// 查询自动调价货币表列表
export function listCurrency(query) {
  return request({
    url: '/shop/currency/list',
    method: 'get',
    params: query
  })
}

// 查询自动调价货币表列表
export function getListCurrency() {
  return request({
    url: '/shop/currency/getList',
    method: 'get',
  })
}

// 查询自动调价货币表详细
export function getCurrency(id) {
  return request({
    url: '/shop/currency/' + id,
    method: 'get'
  })
}

// 新增自动调价货币表
export function addCurrency(data) {
  return request({
    url: '/shop/currency',
    method: 'post',
    data: data
  })
}

// 修改自动调价货币表
export function updateCurrency(data) {
  return request({
    url: '/shop/currency',
    method: 'put',
    data: data
  })
}

// 删除自动调价货币表
export function delCurrency(id) {
  return request({
    url: '/shop/currency/' + id,
    method: 'delete'
  })
}

// 导出自动调价货币表
export function exportCurrency(query) {
  return request({
    url: '/shop/currency/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCurrencyDetailsData(id) {
  return request({
    url:'/shop/currency/details/' + id,
    method:'get',
  })
}
