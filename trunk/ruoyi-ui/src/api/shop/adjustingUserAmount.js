import request from '@/utils/request'

// 查询账户调整申请列表
export function listAdjustingUserAmount(query) {
  return request({
    url: '/shop/adjustingUserAmount/list',
    method: 'get',
    params: query
  })
}

// 查询账户调整申请详细
export function getAdjustingUserAmount(id) {
  return request({
    url: '/shop/adjustingUserAmount/' + id,
    method: 'get'
  })
}

// 新增账户调整申请
export function addAdjustingUserAmount(data) {
  return request({
    url: '/shop/adjustingUserAmount',
    method: 'post',
    data: data
  })
}

// 修改账户调整申请
export function updateAdjustingUserAmount(data) {
  return request({
    url: '/shop/adjustingUserAmount',
    method: 'put',
    data: data
  })
}

// 删除账户调整申请
export function delAdjustingUserAmount(id) {
  return request({
    url: '/shop/adjustingUserAmount/' + id,
    method: 'delete'
  })
}

// 导出账户调整申请
export function exportAdjustingUserAmount(query) {
  return request({
    url: '/shop/adjustingUserAmount/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getAdjustingUserAmountDetailsData(id) {
  return request({
    url:'/shop/adjustingUserAmount/details/' + id,
    method:'get',
  })
}
