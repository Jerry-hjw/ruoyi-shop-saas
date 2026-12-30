import request from '@/utils/request'

// 查询分销商列表
export function listDistributor(query) {
  return request({
    url: '/shop/distributor/list',
    method: 'get',
    params: query
  })
}

// 获取分销商下拉框列表
export function getSelectList() {
  return request({
    url: '/shop/distributor/getSelectList',
    method: 'get',
  })
}

// 查询分销商详细
export function getDistributor(id) {
  return request({
    url: '/shop/distributor/' + id,
    method: 'get'
  })
}

// 新增分销商
export function addDistributor(data) {
  return request({
    url: '/shop/distributor',
    method: 'post',
    data: data
  })
}

// 修改分销商
export function updateDistributor(data) {
  return request({
    url: '/shop/distributor',
    method: 'put',
    data: data
  })
}

export function approveDistributor(data) {
  return request({
    url: '/shop/distributor/approval',
    method: 'put',
    data: data
  })
}

export function changeStatus(data) {
  return request({
    url: '/shop/distributor/changeStatus',
    method: 'put',
    data: data
  })
}

// 删除分销商
export function delDistributor(id) {
  return request({
    url: '/shop/distributor/' + id,
    method: 'delete'
  })
}

// 导出分销商
export function exportDistributor(query) {
  return request({
    url: '/shop/distributor/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getDistributorDetailsData(id) {
  return request({
    url: '/shop/distributor/details/' + id,
    method: 'get'
  })
}

export function listShopMember(id) {
  return request({
    url: '/shop/distributor/listShopMember',
    method: 'get'
  })
}

// 获取会员等级字典
export function memberLevelOptions() {
  return request({
    url: '/shop/distributor/member/level',
    method: 'get'
  })
}

//获取分销概况
export function getAmountOfMoney() {
  return request({
    url: '/shop/distributor/getAmountOfMoney',
    method: 'get'
  })
}
