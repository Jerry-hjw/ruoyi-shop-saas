import request from '@/utils/request'
export function fetchList(cid,params) {
  return request({
    url:'/shop/attribute/list/'+cid,
    method:'get',
    params:params
  })
}

export function getSpecAndParamListByCid(cid) {
  return request({
    url:'/shop/attribute/getSpecAndParamListByCid/'+cid,
    method:'get',
  })
}

export function getSpecAndParamList(params) {
  // if (!params||params.length())return
  return request({
    url:'/shop/attribute/getSpecAndParamList/'+params,
    method:'get',
    params:params
  })
}

export function deleteProductAttr(data) {
  return request({
    url:'/shop/attribute/delete',
    method:'post',
    data:data
  })
}

export function createProductAttr(data) {
  return request({
    url:'/shop/attribute/create',
    method:'post',
    data:data
  })
}

export function updateProductAttr(id,data) {
  return request({
    url:'/shop/attribute/update/'+id,
    method:'post',
    data:data
  })
}
export function getProductAttr(id) {
  return request({
    url:'/shop/attribute/'+id,
    method:'get'
  })
}

export function getProductAttrInfo(productCategoryId) {
  return request({
    url:'/shop/attribute/attrInfo/'+productCategoryId,
    method:'get'
  })
}
