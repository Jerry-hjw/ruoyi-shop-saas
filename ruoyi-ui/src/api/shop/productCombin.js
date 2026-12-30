import request from '@/utils/request'
export function getSinglProductList(params) {
  return request({
    url:'/shop/shopProductCombin/getSinglProductList',
    method:'get',
    params:params
  })
}

export function getSinglProductList2(params) {
  return request({
    url:'/shop/shopProductCombin/erp/getSinglProductList',
    method:'get',
    params:params
  })
}



export function getSinglProduct(params) {
  return request({
    url:'/shop/shopProductCombin/getSinglProduct/'+params,
    method:'get'
  })
}

//跟据ID和warehouseType 进行查询
export function getSinglProduct2(params) {
  return request({
    url:'/shop/shopProductCombin/getSinglProduct2/'+params.id+'/' + params.warehouseType,
    method:'post'
  })
}

//跟据ID和warehouseType进行查询
export function getSinglProduct3(params) {
  return request({
    url:'/shop/shopProductCombin/getSinglProduct3/'+params.id+'/' + params.warehouseType,
    //url:`/shopProductCombin/getSinglProduct3/${params.id}/${params.warehouseType}`,
    method:'post'
  })
}

//跟据productId 、warehouseType以及 productSkuId 进行查询
export function getProductInfo(query) {
  return request({
    url:'/shop/shopProductCombin/getProductInfo',
    method:'post',
    params: query
  })
}

export function getWarehouseSingleProduct(id, warehouseType) {
  return request({
    url: '/shop/shopProductCombin/getWarehouseSingleProduct/' + id,
    method: 'get',
    params: {
      warehouseType : warehouseType
    }
  })
}



export function createProduct(data) {
  if (data.bondedWarehouse && data.bondedWarehouse.length === 0) {
    data.bondedWarehouse = null;
  }
  if (data.domesticWarehouse && data.domesticWarehouse.length === 0) {
    data.domesticWarehouse = null;
  }
  if (data.overseasWarehouse && data.overseasWarehouse.length === 0) {
    data.overseasWarehouse = null;
  }

  return request({
    url:'/shop/shopProductCombin/create',
    method:'post',
    data:data
  })
}

export function updateProduct(id,data) {
  return request({
    url:'/shop/shopProductCombin/update/'+id,
    method:'post',
    data:data
  })
}

export function getProduct(id) {
  return request({
    url:'/shop/shopProductCombin/updateInfo/'+id,
    method:'get',
  })
}

export function getProductList() {
  return request({
    url:'/shop/shopProductCombin/list',
    method:'get',
  })
}

export function getProductModelList(params) {
  return request({
    url:'/shop/shopProductCombin/getProductList',
    method:'get',
    params:params
  })
}

