import request from '@/utils/request'

// 获取商品rfid列表
export function getProductRfidList(query) {
  return request({
    url: '/erp/rfid/getProductRfidList',
    method: 'get',
    params: query
  })
}

export function exportProductRfidList(query) {
  return request({
    url: '/erp/rfid/exportProductRfidList',
    method: 'get',
    params: query
  })
}

// 打印rfid标签
export function toPrintRfid(query) {
  return request({
    url: '/erp/rfid/toPrintRfid',
    method: 'post',
    params: query
  })
}

// 替换仓库商品
export function chooseWarehouseProduct(query) {
  return request({
    url: '/erp/rfid/chooseWarehouseProduct',
    method: 'post',
    params: query
  })
}

// 打印rfid标签
export function toPrintRfidAgain(query) {
  return request({
    url: '/erp/rfid/toPrintRfidAgain',
    method: 'post',
    params: query
  })
}

//获取总打印状态
export function queryTotalPrintStatus() {
  return request({
    url: '/erp/rfid/queryTotalPrintStatus',
    method: 'get'
  })
}
