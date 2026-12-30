import request from '@/utils/request'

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
    url:'/shop/shopProductCombinRemovable/create',
    method:'post',
    data:data
  })
}

export function updateProduct(id,data) {
  return request({
    url:'/shop/shopProductCombinRemovable/update/'+id,
    method:'post',
    data:data
  })
}


