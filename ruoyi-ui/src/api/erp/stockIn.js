import request from '@/utils/request'

// 查询【请填写功能名称】列表
export function listIn(query) {
  return request({
    url: '/erp/in/list',
    method: 'get',
    params: query
  })
}

export function getSkuList(id) {
  return request({
    url:'/shop/stock/getList',
    method:'get',
  })
}

// 查询【规格】详细
export function getAttribute(query) {
  return request({
    url: '/shop/attribute/getErpList',
    method: 'get',
    params: query
  })
}

// 查询【规格】详细
export function getStockInById(id) {
  return request({
    url: '/erp/in/getStockInById/'+ id,
    method: 'get',
  })
}



// 添加进仓记录
export function addStockIn(query) {
  return request({
    url: '/erp/in/addStockIn',
    method: 'post',
    params: query
  })
}


// 添加进仓记录
export function createStockIn(data) {
  return request({
    url: '/erp/in/',
    method: 'post',
    data: data
  })
}


//拒绝审批
export function rejectStockIn(query) {
  return request({
    url: '/erp/in/rejectStockIn',
    method: 'post',
    params: query
  })
}

//同意入库
export function addStorage(query) {
  return request({
    url: '/erp/in/addStorage',
    method: 'post',
    params: query
  })
}

//修改内容
export function updateByStockIn(data) {
  return request({
    url: '/erp/in/',
    method: 'put',
    data: data
  })
}




// 查询【规格】详细
export function productList(query) {
  return request({
    url: '/shop/attribute/productList',
    method: 'get',
    params: query
  })
}


// 查询【请填写功能名称】详细
export function getIn(id) {
  return request({
    url: '/erp/in/' + id,
    method: 'get'
  })
}


// 修改【请填写功能名称】
export function updateIn(data) {
  return request({
    url: '/erp/in',
    method: 'put',
    data: data
  })
}

// 删除【请填写功能名称】
export function delIn(id) {
  return request({
    url: '/erp/in/' + id,
    method: 'delete'
  })
}

// 导出【请填写功能名称】
export function exportIn(query) {
  return request({
    url: '/erp/in/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getInDetailsData(id) {
  return request({
    url: '/erp/in/details/' + id,
    method: 'get'
  })
}

// 获取仓库列表
export function listWareHouse(id) {
  return request({
    url: '/erp/in/listWareHouse',
    method: 'get'
  })
}

//取消已审核的进仓单
export function cancel(id) {
  return request({
    url:'/erp/in/cancel/' + id,
    method:'put',
  })
}

//导出进仓单报表
export function expectReport(id) {
  return request({
    url:'/erp/in/exportReport/' + id,
    method:'get',
  })
}
