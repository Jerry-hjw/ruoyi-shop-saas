import request from '@/utils/request'

// 查询业务代码列表
export function listBusiness(query) {
  return request({
    url: '/tx/business/list',
    method: 'get',
    params: query
  })
}

// 查询业务代码详细
export function getBusiness(id) {
  return request({
    url: '/tx/business/' + id,
    method: 'get'
  })
}

// 新增业务代码
export function addBusiness(data) {
  return request({
    url: '/tx/business',
    method: 'post',
    data: data
  })
}

// 修改M业务代码
export function updateBusiness(data) {
  return request({
    url: '/tx/business',
    method: 'put',
    data: data
  })
}

// 刪除业务代码
export function delBusiness(id) {
  return request({
    url: '/tx/business/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportBusiness(query) {
  return request({
    url: '/tx/business/export',
    method: 'get',
    params: query
  })
}

// 下载用户导入模板
export function importTemplate() {
  return request({
    url: '/tx/business/importTemplate',
    method: 'get'
  })
}
