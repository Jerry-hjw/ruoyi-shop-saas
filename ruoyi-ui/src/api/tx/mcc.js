import request from '@/utils/request'

// 查询Mcc行业代码列表
export function listMcc(query) {
  return request({
    url: '/tx/mcc/list',
    method: 'get',
    params: query
  })
}

// 查询Mcc行业代码详细
export function getMcc(id) {
  return request({
    url: '/tx/mcc/' + id,
    method: 'get'
  })
}

// 新增Mcc行业代码
export function addMcc(data) {
  return request({
    url: '/tx/mcc',
    method: 'post',
    data: data
  })
}

// 修改Mcc行业代码
export function updateMcc(data) {
  return request({
    url: '/tx/mcc',
    method: 'put',
    data: data
  })
}

// 刪除Mcc行业代码
export function delMcc(id) {
  return request({
    url: '/tx/mcc/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportMcc(query) {
  return request({
    url: '/tx/mcc/export',
    method: 'get',
    params: query
  })
}

// 下载用户导入模板
export function importTemplate() {
  return request({
    url: '/tx/mcc/importTemplate',
    method: 'get'
  })
}
