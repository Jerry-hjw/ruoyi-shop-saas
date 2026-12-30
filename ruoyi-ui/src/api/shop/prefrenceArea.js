import request from '@/utils/request'
export function fetchList() {
  return request({
    url:'/shop/prefrenceArea/listAll',
    method:'get',
  })
}
