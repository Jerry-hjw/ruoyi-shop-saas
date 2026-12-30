import request from '@/utils/request'

// 查询生產酒莊及系列代碼列表
export function listWinery(query) {
  return request({
    url: '/shop/shopCodeOriginWinery/list',
    method: 'get',
    params: query
  })
}

export function listAllParentWinery(query) {
  return request({
    url: '/shop/shopCodeOriginWinery/list/AllParent',
    method: 'get',
    params: query
  })
}

// 查询生產酒莊及系列代碼详细
export function getWinery(id) {
  return request({
    url: '/shop/shopCodeOriginWinery/' + id,
    method: 'get'
  })
}

// 新增生產酒莊及系列代碼
export function addWinery(data) {
  return request({
    url: '/shop/shopCodeOriginWinery',
    method: 'post',
    data: data
  })
}

// 修改生產酒莊及系列代碼
export function updateWinery(data) {
  return request({
    url: '/shop/shopCodeOriginWinery',
    method: 'put',
    data: data
  })
}

// 删除生產酒莊及系列代碼
export function delWinery(id) {
  return request({
    url: '/shop/shopCodeOriginWinery/' + id,
    method: 'delete'
  })
}

// 导出生產酒莊及系列代碼
export function exportWinery(query) {
  return request({
    url: '/shop/shopCodeOriginWinery/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getWineryDetailsData(id) {
  return request({
    url: '/shop/shopCodeOriginWinery/details/' + id,
    method: 'get'
  })
}
