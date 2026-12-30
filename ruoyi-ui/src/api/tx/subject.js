import request from '@/utils/request'

// 查询交易标管理列表
export function listSubject(query) {
  return request({
    url: '/tx/subject/list',
    method: 'get',
    params: query
  })
}

// 查询交易标管理详细
export function getSubject(id) {
  return request({
    url: '/tx/subject/' + id,
    method: 'get'
  })
}

// 新增交易标管理
export function addSubject(data) {
  return request({
    url: '/tx/subject',
    method: 'post',
    data: data
  })
}

// 修改交易标管理
export function updateSubject(data) {
  return request({
    url: '/tx/subject',
    method: 'put',
    data: data
  })
}

// 删除交易标管理
export function delSubject(id) {
  return request({
    url: '/tx/subject/' + id,
    method: 'delete'
  })
}

// 导出交易标管理
export function exportSubject(query) {
  return request({
    url: '/tx/subject/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSubjectDetailsData(id) {
  return request({
    url:'/tx/subject/details/' + id,
    method:'get',
  })
}
