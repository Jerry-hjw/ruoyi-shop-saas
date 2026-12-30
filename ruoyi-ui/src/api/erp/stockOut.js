import request from '@/utils/request'

// 查询出仓单列表
export function listOut(query) {
  return request({
    url: '/erp/out/list',
    method: 'get',
    params: query
  })
}



// 查询【规格】详细
export function getStockOutById(id) {
  return request({
    url: '/erp/out/getStockOutById/'+ id,
    method: 'get',
  })
}

// 查询【规格】详细 --海外自提
export function getStockOutOvById(id) {
  return request({
    url: '/erp/out/getStockOutOvById/'+ id,
    method: 'get',
  })
}

// 查询出仓单详细
export function getOut(id) {
  return request({
    url: '/erp/out/' + id,
    method: 'get'
  })
}

// 新增出仓单
export function addStockOut(data) {
  return request({
    url: '/erp/out/',
    method: 'post',
    data: data
  })
}

// 修改出仓单
export function updateStockOut(data) {
  return request({
    url: '/erp/out/',
    method: 'put',
    data: data
  })
}
//审批出仓单
export function approveStockOut(data) {
  return request({
    url: '/erp/out/approveStockOut',
    method: 'get',
    params: data
  })
}

// 删除出仓单
export function delStockOut(id) {
  return request({
    url: '/erp/out/' + id,
    method: 'delete'
  })
}

// 导出出仓单
export function exportOut(query) {
  return request({
    url: '/erp/out/export',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getOutDetailsData(id) {
  return request({
    url:'/erp/out/details/' + id,
    method:'get',
  })
}

//编辑物流信息
export function editExpress(data){
  return request({
    url: '/erp/out/editExpress',
    method: 'post',
/*    headers: { //添加请求头
      "Content-Type": "multipart/form-data",
    },*/
    data: data
  })
}

//获取系统参数：限制明细条数
export function getErpDetailListSizeLimit() {
  return request({
    url:'/erp/out/getErpDetailListSizeLimit',
    method:'get',
  })
}

//取消已审核的出仓单
export function cancel(id) {
  return request({
    url:'/erp/out/cancel/' + id,
    method:'put',
  })
}

//取消已审核的出仓单 -- 海外
export function cancelOv(query) {
  return request({
    url:'/erp/out/cancelOv/',
    method:'put',
    params: query
  })
}

//导出出仓单报表
export function expectReport(id) {
  return request({
    url: '/erp/out/exportReport/' + id,
    method: 'get',
  })
}
  //获取物流单详细信息
export function getWaybillInfo(id){
    return request({
      url:'/erp/out/waybillInfo/'+id,
      method:'get'
    })
}
