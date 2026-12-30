import request from '@/utils/request'

// 查询参数配置列表
export function listConfigType(query) {
  return request({
    url: '/system/configType/list',
    method: 'get',
    params: query
  })
}

// 查询参数配置详细
export function getConfigType(id) {
  return request({
    url: '/system/configType/' + id,
    method: 'get'
  })
}

// 新增参数配置
export function addConfigType(data) {
  return request({
    url: '/system/configType',
    method: 'post',
    data: data
  })
}

// 修改参数配置
export function updateConfigType(data) {
  return request({
    url: '/system/configType',
    method: 'put',
    data: data
  })
}

// 刪除参数配置
export function delConfigType(id) {
  return request({
    url: '/system/configType/' + id,
    method: 'delete'
  })
}

// 导出参数配置
export function exportConfigType(query) {
  return request({
    url: '/system/configType/export',
    method: 'get',
    params: query
  })
}


