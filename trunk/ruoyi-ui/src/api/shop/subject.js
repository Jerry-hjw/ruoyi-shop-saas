import request from '@/utils/request'
export function fetchListAll() {
  return request({
    url:'/shop/subject/listAll',
    method:'get',
  })
}

export function fetchList(params) {
  return request({
    url:'/shop/subject/list',
    method:'get',
    params:params
  })
}
