import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listFriendLink(query) {
  return request({
    url: '/cms/friendLink/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getFriendLink(id) {
  return request({
    url: '/cms/friendLink/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addFriendLink(data) {
  return request({
    url: '/cms/friendLink',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateFriendLink(data) {
  return request({
    url: '/cms/friendLink/edit',
    method: 'post',
    data: data
  })
}

// 刪除【请填写功能名称】
export function delFriendLink(id) {
  return request({
    url: '/cms/friendLink/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportFriendLink(query) {
  return request({
    url: '/cms/friendLink/export',
    method: 'get',
    params: query
  })
}
