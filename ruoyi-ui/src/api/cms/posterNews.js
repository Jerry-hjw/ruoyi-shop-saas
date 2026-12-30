import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listPosterNews(query) {
  return request({
    url: '/cms/posterNews/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getPosterNews(id) {
  return request({
    url: '/cms/posterNews/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addPosterNews(data) {
  return request({
    url: '/cms/posterNews',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updatePosterNews(data) {
  return request({
    url: '/cms/posterNews',
    method: 'put',
    data: data
  })
}

// 刪除【请填写功能名称】
export function delPosterNews(id) {
  return request({
    url: '/cms/posterNews/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportPosterNews(query) {
  return request({
    url: '/cms/posterNews/export',
    method: 'get',
    params: query
  })
}

// 修改【修改狀態】
export function changeStatus(data) {
  return request({
    url: '/cms/posterNews/' + data.id,
    method: 'put',
    data: data.newStatus
  })
}
