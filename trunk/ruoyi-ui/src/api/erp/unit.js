import request from '@/utils/request'

// 查询计量单位列表
export function listUnit(query) {
  return request({
    url: '/system/unit/list',
    method: 'get',
    params: query
  })
}

// 查询计量单位详细
export function getUnit(id) {
  return request({
    url: '/system/unit/' + id,
    method: 'get'
  })
}

// 新增计量单位
export function addUnit(data) {
  return request({
    url: '/system/unit',
    method: 'post',
    data: data
  })
}

// 修改计量单位
export function updateUnit(data) {
  return request({
    url: '/system/unit',
    method: 'put',
    data: data
  })
}

// 删除计量单位
export function delUnit(id) {
  return request({
    url: '/system/unit/' + id,
    method: 'delete'
  })
}

// 导出计量单位
export function exportUnit(query) {
  return request({
    url: '/system/unit/export',
    method: 'get',
    params: query
  })
}

// 获取详情数据
export function getUnitDetailsData(id) {
  return request({
    url: '/system/unit/details/' + id,
    method: 'get'
  })
}

// 获取所有UNIT记录
export function listAllUnit() {
  return request({
    url: '/system/unit/listAllUnit',
    method: 'get'
  })
}


// 执行
export function doOperate() {
  return request({
    url: '/system/unit/operate' ,
    method: 'get'
  })
}

// 执行
export function doTest1() {
  return request({
    url: '/system/unit/test1' ,
    method: 'get'
  })
}

// 执行
export function doTest2() {
  return request({
    url: '/system/unit/test2' ,
    method: 'get'
  })
}


