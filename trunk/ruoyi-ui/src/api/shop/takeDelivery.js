import request from '@/utils/request'

export function getTakeRecordList(params) {
  return request({
    url:'/pickUp/record/list',
    method:'get',
    params:params
  })
}

export function getRecordDetail(id) {
  return request({
    url:'/pickUp/record/'+id,
    method:'get'
  });
}

export function exportDelivery(params) {
  return request({
    url:'/pickUp/record/export',
    method:'get',
    params:params
  })
}

export function exportDoc(id) {
  return request({
    url:'/pickUp/record/exportDoc',
    method:'get',
    params:{id : id}
  })
}

export function exportPdf(id) {
  return request({
    url:'/pickUp/record/exportPdf',
    method:'get',
    params:{id : id}
  })
}

export function getDetail(id) {
  return request({
    url:'/pickUp/record/getDetail/'+id,
    method:'get'
  });
}

export function getDetailByQuery(params) {
  return request({
    url:'/pickUp/record/getDetail',
    method:'get',
    params:params
  });
}

export function getDetailForStockIn(params) {
  return request({
    url:'/pickUp/record/getDetailForStockIn',
    method:'get',
    params:params
  });
}
