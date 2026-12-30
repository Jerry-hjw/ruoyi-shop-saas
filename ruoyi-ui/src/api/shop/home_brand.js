import request from '@/utils/request'

// 查询首页推荐品牌列表
export function listHome_brand(query) {
  return request({
    url: '/shop/home_brand/list',
    method: 'get',
    params: query
  })
}

// 查询首页推荐品牌详细
export function getHome_brand(id) {
  return request({
    url: '/shop/home_brand/' + id,
    method: 'get'
  })
}

// 新增首页推荐品牌
export function addHome_brand(id) {
  console.log("id:" + id);
  return request({
    url: '/shop/home_brand/' +id,
    method: 'post',
  })
}

// 修改首页推荐品牌
export function updateHome_brand(data) {
  return request({
    url: '/shop/home_brand',
    method: 'put',
    data: data
  })
}

// 删除首页推荐品牌
export function delHome_brand(id) {
  return request({
    url: '/shop/home_brand/' + id,
    method: 'delete'
  })
}

// 导出首页推荐品牌
export function exportHome_brand(query) {
  return request({
    url: '/shop/home_brand/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getHome_brandDetailsData(id) {
  return request({
    url:'/shop/home_brand/details/' + id,
    method:'get',
  })
}
export function updateRecommendStatus(params) {
  console.log(params)
  return request({
    url:'/shop/home_brand/recommendStatus',
    method:'POST',
    contentType:"application/json;charset=utf-8",
    data:params
  })
}
export function updateHomeBrandSort(params) {
  return request({
    url:'/shop/home_brand/updateHomeBrandSort',
    method:'post',
    data:params
  })
}
