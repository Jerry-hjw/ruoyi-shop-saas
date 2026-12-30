import request from '@/utils/request'
export function fetchList(params) {
  return request({
    url:'/shop/home/newProduct/list',
    method:'get',
    params:params
  })
}

//查询选择商品列表
export function fetchProductList(param) {
  return request({
    url: '/shop/home/newProduct/selseList',
    method: 'get',
    params: param
  })
}

export function updateRecommendStatus(params) {
  console.log("params:",params.toString())
  return request({
    url:'/shop/home/newProduct/update/recommendStatus',
    method:'post',
    params:params
  })
}

export function deleteNewProduct(params) {
  return request({
    url:'/shop/home/newProduct/delete',
    method:'post',
    params:params
  })
}

export function createNewProduct(params) {
  return request({
    url:'/shop/home/newProduct/create',
    method:'post',
    params:params
  })
}

//批量插入新品推荐商品
export function createProduct(data) {
  console.log("data:" + JSON.stringify(data));
  return request({
    url: '/shop/home/newProduct/createProduct',
    method: 'post',
    data: data
  })
}

export function updateNewProductSort(params) {
  return request({
    url:'/shop/home/newProduct/update/sort/'+params.id,
    method:'post',
    params:params
  })
}

export function searchWarehouseType(productId) {

  const data = {
    productId
  }
  return request({
    url: '/shop/home/newProduct/get/warehouseType',
    method: 'get',
    params: data
  })
}
