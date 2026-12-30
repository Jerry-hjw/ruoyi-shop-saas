import request from '@/utils/request'

// 查询会员等级列表
export function listLevel(query) {
  return request({
    url: '/shop/level/list',
    method: 'get',
    params: query
  })
}

export function listAllLevel(query) {
  return request({
    url: '/shop/level/list/all',
    method: 'get',
    params: query
  })
}

// 查询会员等级详细
export function getLevel(id) {
  return request({
    url: '/shop/level/' + id,
    method: 'get'
  })
}

// 新增会员等级
export function addLevel(data) {
  return request({
    url: '/shop/level',
    method: 'post',
    data: data
  })
}

// 修改会员等级
export function updateLevel(data) {
  return request({
    url: '/shop/level',
    method: 'put',
    data: data
  })
}

// 删除会员等级
export function delLevel(id) {
  return request({
    url: '/shop/level/' + id,
    method: 'delete'
  })
}

// 导出会员等级
export function exportLevel(query) {
  return request({
    url: '/shop/level/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getLevelDetailsData(id) {
  return request({
    url: '/shop/level/details/' + id,
    method: 'get',
  })
}
