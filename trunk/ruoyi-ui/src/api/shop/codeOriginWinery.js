import request from '@/utils/request'
export function fetchCodeOriginWineryTreeList() {
  return request({
    url:'/shop/shopCodeOriginWinery/treeList',
    method:'get',
  })
}
export function fetchCodeOriginWineryListAll() {
  return request({
    url:'/shop/shopCodeOriginWinery/listAll',
    method:'get',
  })
}

