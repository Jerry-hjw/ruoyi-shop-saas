import request from '@/utils/request'

// 查询秒殺活動時間列表
export function listSecondkillActivityTime(query) {
  return request({
    url: '/shop/secondkillActivityTime/list',
    method: 'get',
    params: query
  })
}

// 查询秒殺活動時間详细
export function getSecondkillActivityTime(id) {
  return request({
    url: '/shop/secondkillActivityTime/' + id,
    method: 'get'
  })
}

// 新增秒殺活動時間
export function addSecondkillActivityTime(data) {
  return request({
    url: '/shop/secondkillActivityTime',
    method: 'post',
    data: data
  })
}

// 修改秒殺活動時間
export function updateSecondkillActivityTime(data) {
  return request({
    url: '/shop/secondkillActivityTime',
    method: 'put',
    data: data
  })
}

// 删除秒殺活動時間
export function delSecondkillActivityTime(id) {
  return request({
    url: '/shop/secondkillActivityTime/' + id,
    method: 'delete'
  })
}

// 导出秒殺活動時間
export function exportSecondkillActivityTime(query) {
  return request({
    url: '/shop/secondkillActivityTime/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSecondkillActivityTimeDetailsData(id) {
  return request({
    url:'/shop/secondkillActivityTime/details/' + id,
    method:'get',
  })
}

