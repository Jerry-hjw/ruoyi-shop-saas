import request from '@/utils/request'

// 查询打印机状态
export function listPrint(query) {
  return request({
    url: '/monitor/print/list',
    method: 'get',
    params: query
  })
}

// 恢复打印机
export function updatePrint(data) {
  return request({
    url: '/monitor/print',
    method: 'put',
    data: data
  })
}
