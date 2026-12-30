import request from '@/utils/request'

// 查询文章列表
export function listArticle(query) {
  return request({
    url: '/cms/article/list',
    method: 'get',
    params: query
  })
}

// 查询文章详细
export function getArticle(id) {
  return request({
    url: '/cms/article/' + id,
    method: 'get'
  })
}

// 新增文章
export function addArticle(data) {
  return request({
    url: '/cms/article',
    method: 'post',
    data: data
  })
}

// 修改文章
export function updateArticle(data) {
  return request({
    url: '/cms/article',
    method: 'put',
    data: data
  })
}

// 删除文章
export function delArticle(id) {
  return request({
    url: '/cms/article/' + id,
    method: 'delete'
  })
}

// 导出文章
export function exportArticle(query) {
  return request({
    url: '/system/article/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getArticleDetailsData(id) {
  return request({
    url: '/cms/article/details/' + id,
    method: 'get',
  })
}

export function updateArticleStatus(id, status) {
  console.log(id);
  console.log(status);
  return request({
    url: '/cms/article/updateStatus/' + id,
    method: 'post',
    params: {
      status: status
    }
  })
}
