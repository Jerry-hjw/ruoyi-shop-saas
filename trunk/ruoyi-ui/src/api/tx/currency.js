import request from '@/utils/request'

// 查询货币代码列表
export function listCurrency(query) {
  return request({
    url: '/tx/currency/list',
    method: 'get',
    params: query
  })
}

// 查询货币代码详细
export function getCurrency(id) {
  return request({
    url: '/tx/currency/' + id,
    method: 'get'
  })
}

// 新增货币代码
export function addCurrency(data) {
  return request({
    url: '/tx/currency',
    method: 'post',
    data: data
  })
}

// 修改货币代码信息
export function updateCurrency(data) {
  return request({
    url: '/tx/currency',
    method: 'put',
    data: data
  })
}

// 刪除货币代码
export function delCurrency(id) {
  return request({
    url: '/tx/currency/' + id,
    method: 'delete'
  })
}
// 角色状态修改
export function changeRoleStatus(id, status) {
  const data = {
    id,
    status
  }
  return request({
    url: '/tx/currency/changeStatus',
    method: 'put',
    data: data
  })
}
// 导出货币代码
export function exportCurrency(query) {
  return request({
    url: '/tx/currency/export',
    method: 'get',
    params: query
  })
}

export function getCurrencies() {
  return request({
    url: '/tx/currency/getCurrencies',
    methods: 'get',
  })

}
