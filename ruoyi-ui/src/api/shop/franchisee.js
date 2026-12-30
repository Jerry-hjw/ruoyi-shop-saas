import request from '@/utils/request'

// 查询【加盟商】列表
export function listFranchisee(query) {
  return request({
    url: '/shop/franchisee/list',
    method: 'get',
    params: query
  })
}

export function getAllFranchisee() {
  return request({
    url: '/shop/franchisee/allList',
    method: 'get'
  })
}

// 查询【加盟商】详细
export function getFranchisee(id) {
  return request({
    url: '/shop/franchisee/' + id,
    method: 'get'
  })
}

// 新增【加盟商】
export function addFranchisee(data) {
  return request({
    url: '/shop/franchisee',
    method: 'post',
    data: data
  })
}

// 修改【加盟商】
export function updateFranchisee(data) {
  return request({
    url: '/shop/franchisee',
    method: 'put',
    data: data
  })
}

// 删除【加盟商】
export function delFranchisee(id) {
  return request({
    url: '/shop/franchisee/' + id,
    method: 'delete'
  })
}

// 导出【加盟商】
export function exportFranchisee(query) {
  return request({
    url: '/shop/franchisee/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getFranchiseeDetailsData(id) {
  return request({
    url:'/shop/franchisee/details/' + id,
    method:'get',
  })
}

// 查询可成为加盟商的会员
export function getMember(type) {
  return request({
    url: '/shop/franchisee/getMemberList/' + type,
    method: 'get'
  })
}

// 查询省份
export function getProvinceList(type) {
  return request({
    url: '/shop/franchisee/getProvinceList/' + type,
    method: 'get'
  })
}
//获取城市
export function getCityList(type) {
  return request({
    url:'/shop/franchisee/getCityList/' + type,
    method:'get',
  })
}

//获取地区
export function getAreaList() {
  return request({
    url:'/shop/franchisee/getAreaList',
    method:'get',
  })
}

// 修改【加盟商】
export function auditFranchisee(data) {
  return request({
    url: '/shop/franchisee/audit',
    method: 'put',
    data: data
  })
}

export function changeStatus(data) {
  return request({
    url: '/shop/franchisee/changeStatus',
    method: 'put',
    data: data
  })
}

