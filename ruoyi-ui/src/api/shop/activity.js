import request from '@/utils/request'

// 查询secondkillActivity列表
export function listActivity(query) {
  return request({
    url: '/shop/activity/list',
    method: 'get',
    params: query
  })
}

// 查询secondkillActivity详细
export function getActivity(id) {
  return request({
    url: '/shop/activity/' + id,
    method: 'get'
  })
}

// 新增secondkillActivity
export function addActivity(data) {
  return request({
    url: '/shop/activity',
    method: 'post',
    data: data
  })
}

// 修改secondkillActivity
export function updateActivity(data) {
  return request({
    url: '/shop/activity',
    method: 'put',
    data: data
  })
}

export function updateActivityOffShelf(data) {
  return request({
    url: '/shop/activity/updateActivityOffShelf',
    method: 'put',
    data: data
  })
}

// 删除secondkillActivity
export function delActivity(id) {
  return request({
    url: '/shop/activity/' + id,
    method: 'delete'
  })
}

// 导出secondkillActivity
export function exportActivity(query) {
  return request({
    url: '/shop/secondkillActivity/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getActivityDetailsData(id) {
  return request({
    url:'/shop/activity/details/' + id,
    method:'get',
  })
}

export function changeStatus(data) {
  return request({
    url:'/shop/activity/changeStatus',
    methods:'put',
    data:data
  })
}

export function auditActivity(data) {
  return request({
    url: '/shop/activity/audit',
    method: 'put',
    data: data
  })
}

//复制精选活动
export function copyActivity(id) {
  return request({
    url:'/shop/activity/copyActivity/' + id,
    method:'get',
  })
}
