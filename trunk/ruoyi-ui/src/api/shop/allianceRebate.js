import request from '@/utils/request'

// 查询加盟商返利列表
export function listRebate(query) {
  return request({
    url: '/shop/alliance/rebate/list',
    method: 'get',
    params: query
  })
}

// 查询加盟商返利详细
export function getRebate(id) {
  return request({
    url: '/shop/alliance/rebate/' + id,
    method: 'get'
  })
}

// 新增加盟商返利
export function addRebate(data) {
  return request({
    url: '/shop/alliance/rebate',
    method: 'post',
    data: data
  })
}

// 修改加盟商返利
export function updateRebate(data) {
  return request({
    url: '/shop/alliance/rebate',
    method: 'put',
    data: data
  })
}

// 删除加盟商返利
export function delRebate(id) {
  return request({
    url: '/shop/alliance/rebate/' + id,
    method: 'delete'
  })
}

// 导出加盟商返利
export function exportRebate(query) {
  return request({
    url: '/shop/alliance/rebate/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getRebateDetailsData(id) {
  return request({
    url: '/shop/alliance/rebate/details/' + id,
    method: 'get'
  })
}
