import request from '@/utils/request'

// 查询seckillActivity列表
export function listSeckillActivity(query) {
  return request({
    url: '/shop/seckillActivity/list',
    method: 'get',
    params: query
  })
}

// 查询seckillActivity详细
export function getSeckillActivity(id) {
  return request({
    url: '/shop/seckillActivity/' + id,
    method: 'get'
  })
}

// 新增seckillActivity
export function addSeckillActivity(data) {
  return request({
    url: '/shop/seckillActivity',
    method: 'post',
    data: data
  })
}

// 修改seckillActivity
export function updateSeckillActivity(data) {
  return request({
    url: '/shop/seckillActivity',
    method: 'put',
    data: data
  })
}

// 删除seckillActivity
export function delSeckillActivity(id) {
  return request({
    url: '/shop/seckillActivity/' + id,
    method: 'delete'
  })
}

// 导出seckillActivity
export function exportSeckillActivity(query) {
  return request({
    url: '/shop/seckillActivity/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSeckillActivityDetailsData(id) {
  return request({
    url:'/shop/seckillActivity/details/' + id,
    method:'get',
  })
}

export function changeStatus(data) {
  console.log("data:" +JSON.stringify(data))
  return request({
    url:'/shop/seckillActivity/changeStatus',
    methods:'put',
    data:data
  })
}
