import request from '@/utils/request'
import da from "element-ui/src/locale/lang/da";

// 查询secondkillActivity列表
export function listSecondkillActivity(query) {
  return request({
    url: '/shop/secondkillActivity/list',
    method: 'get',
    params: query
  })
}

// 查询secondkillActivity详细
export function getSecondkillActivity(id) {
  return request({
    url: '/shop/secondkillActivity/' + id,
    method: 'get'
  })
}

// 新增secondkillActivity
export function addSecondkillActivity(data) {
  return request({
    url: '/shop/secondkillActivity',
    method: 'post',
    data: data
  })
}

// 修改secondkillActivity
export function updateSecondkillActivity(data) {
  return request({
    url: '/shop/secondkillActivity',
    method: 'put',
    data: data
  })
}

export function updateActivityOffShelf(data) {
  return request({
    url: '/shop/secondkillActivity/updateActivityOffShelf',
    method: 'put',
    data: data
  })
}

// 删除secondkillActivity
export function delSecondkillActivity(id) {
  return request({
    url: '/shop/secondkillActivity/' + id,
    method: 'delete'
  })
}

// 导出secondkillActivity
export function exportSecondkillActivity(query) {
  return request({
    url: '/shop/secondkillActivity/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getSecondkillActivityDetailsData(id) {
  return request({
    url:'/shop/secondkillActivity/details/' + id,
    method:'get',
  })
}

export function changeStatus(data) {
  return request({
    url:'/shop/secondkillActivity/changeStatus',
    methods:'put',
    data:data
  })
}

export function auditActivity(data) {
  return request({
    url: '/shop/secondkillActivity/audit',
    method: 'put',
    data: data
  })
}

export function getSkillProductDetail(data) {
  return request({
    url: '/shop/activitySku/getProductDetail',
    method: 'get',
    params: data
  })
}

//复制秒杀活动
export function copyActivity(id) {
  return request({
    url:'/shop/secondkillActivity/copySpikeActivity/' + id,
    method:'get',
  })
}
