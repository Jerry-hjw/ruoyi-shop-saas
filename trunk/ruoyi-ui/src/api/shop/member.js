import request from '@/utils/request'

// 查询商城会员列表
export function listMember(query) {
  return request({
    url: '/shop/member/list',
    method: 'get',
    params: query
  })
}

// 查询推荐会员列表
export function getRecommendMember(query) {
  return request({
    url: '/shop/member/getRecommendMember',
    method: 'get',
    params: query
  })
}

// 查询商城会员详细
export function getMember(id) {
  return request({
    url: '/shop/member/' + id,
    method: 'get'
  })
}

// 新增商城会员
export function addMember(data) {
  return request({
    url: '/shop/member',
    method: 'post',
    data: data
  })
}

// 修改商城会员
export function updateMember(data) {
  return request({
    url: '/shop/member',
    method: 'put',
    data: data
  })
}

// 删除商城会员
export function delMember(id) {
  return request({
    url: '/shop/member/' + id,
    method: 'delete'
  })
}

// 导出商城会员
export function exportMember(query) {
  return request({
    url: '/shop/member/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getMemberDetailsData(id) {
  return request({
    url:'/shop/member/details/' + id,
    method:'get',
  })
}

// 会员状态修改
export function changeMemberStatus(id, status) {
  const data = {
    id,
    status
  }
  return request({
    url: '/shop/member/changeStatus',
    method: 'put',
    data: data
  })
}

// 会员信息修改
export function changeMemberProfile(data) {
  return request({
    url: '/shop/member/changeStatus',
    method: 'put',
    data: data
  })
}

export function memberLevel() {
  return request({
    url: '/shop/member/getMemberLevel',
    method: 'get'
  })

}

export function fetchSimpleList(params) {
  return request({
    url: '/shop/member/simpleList',
    method: 'get',
    params: params
  })
}

export function exportIntegration(query) {
  return request({
    url: '/shop/member/exportIntegration',
    method: 'get',
    params: query
  })
}

// 会员状态修改
export function changeManualInput(id, isManualInput) {
  const data = {
    id,
    isManualInput
  }
  return request({
    url: '/shop/member/changeManualInput',
    method: 'put',
    data: data
  })
}
