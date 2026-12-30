import request from '@/utils/request'

// 查询商城提现列表
export function listWithdrawRecord(query) {
  return request({
    url: '/shop/withdrawRecord/list',
    method: 'get',
    params: query
  })
}

// 查询商城提现详细
export function getWithdrawRecord(id) {
  return request({
    url: '/shop/withdrawRecord/' + id,
    method: 'get'
  })
}

// 新增商城提现
export function addWithdrawRecord(data) {
  return request({
    url: '/shop/withdrawRecord',
    method: 'post',
    data: data
  })
}

// 修改商城提现
export function updateWithdrawRecord(data) {
  return request({
    url: '/shop/withdrawRecord',
    method: 'put',
    data: data
  })
}

// 删除商城提现
export function delWithdrawRecord(id) {
  return request({
    url: '/shop/withdrawRecord/' + id,
    method: 'delete'
  })
}

// 导出商城提现
export function exportWithdrawRecord(query) {
  return request({
    url: '/shop/withdrawRecord/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getWithdrawRecordDetailsData(id) {
  return request({
    url:'/shop/withdrawRecord/details/' + id,
    method:'get',
  })
}
