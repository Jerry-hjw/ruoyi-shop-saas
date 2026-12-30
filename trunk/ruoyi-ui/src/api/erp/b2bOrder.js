import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listOrder(query) {
  return request({
    url: '/erp/b2bOrder/list',
    method: 'get',
    params: query
  })
}

// 查询【请填写功能名称】详细
export function getOrder(id) {
  return request({
    url: `/erp/b2bOrder/${id}`,
    method: 'get',
  })
}

// 新增【请填写功能名称】
export function addOrder(query) {
  return request({
    url: '/erp/b2bOrder',
    method: 'post',
    params: query
  })
}

// 修改【请填写功能名称】
export function updateOrder(data) {
  return request({
    url: '/erp/b2bOrder',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delOrder(id) {
  return request({
    url: '/erp/b2bOrder/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportOrder(query) {
  return request({
    url: '/erp/b2bOrder/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getOrderDetailsData(id) {
  return request({
    url:'/erp/b2bOrder/details/' + id,
    method:'get',
  })
}

//同意审核
export function auditPass(query) {
  return request({
    url: '/erp/b2bOrder/auditPass',
    method: 'post',
    params: query
  })
}

export function reviewReject(query) {
  return request({
    url: 'erp/b2bOrder/reviewReject',
    method: 'post',
    params: query
  })
}

