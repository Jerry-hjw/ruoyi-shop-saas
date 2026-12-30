import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listNews(query) {
  return request({
    url: '/cms/news/list',
    method: 'get',
    params: query
  })
}

export function getStreetsNameList() {
  return request({
    url: '/cms/news/streetsNameList',
    method: 'get',
  })
}


// 查询【请填写功能名称】详细
export function getNews(id) {
  return request({
    url: '/cms/news/' + id,
    method: 'get'
  })
}

// 新增【请填写功能名称】
export function addNews(data) {
  return request({
    url: '/cms/news',
    method: 'post',
    data: data
  })
}

// 修改【请填写功能名称】
export function updateNews(data) {
  return request({
    url: '/cms/news',
    method: 'put',
    data: data
  })
}

// 刪除【请填写功能名称】
export function delNews(id) {
  return request({
    url: '/cms/news/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportNews(query) {
  return request({
    url: '/cms/news/export',
    method: 'get',
    params: query
  })
}

// 獲取消息狀態枚舉
export function getNewsEnum() {
  return request({
    url: '/cms/news/getNewsEnum',
    method: 'get',
  })
}

// 修改【修改狀態】
export function changeStatus(data) {
  return request({
    url: '/cms/news/' + data.id,
    method: 'put',
    data: data.newStatus
  })
}

//获取详情数据
export function getDetailsData(id) {
  return request({
    url:'/cms/news/details/' + id,
    method:'get',
  })
}
