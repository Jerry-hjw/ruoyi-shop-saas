import request from '@/utils/request'

// 查询商品评论列表
export function listComment(query) {
  return request({
    url: '/shop/comment/list',
    method: 'get',
    params: query
  })
}

// 查询商品评论详细
export function getComment(id) {
  return request({
    url: '/shop/comment/' + id,
    method: 'get'
  })
}

// 新增商品评论
export function addComment(data) {
  return request({
    url: '/shop/comment',
    method: 'post',
    data: data
  })
}

// 修改商品评论
export function updateComment(data) {
  return request({
    url: '/shop/comment',
    method: 'put',
    data: data
  })
}

// 删除商品评论
export function delComment(id) {
  return request({
    url: '/shop/comment/' + id,
    method: 'delete'
  })
}

// 导出商品评论
export function exportComment(query) {
  return request({
    url: '/shop/comment/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getCommentDetailsData(id) {
  return request({
    url:'/shop/comment/details/' + id,
    method:'get',
  })
}
