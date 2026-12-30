import request from '@/utils/request'

export function getReportTypeList(){
  return request({
    url: '/shop/report/list',
    method: 'get'
  })
}

// 导出报表
export function exportReport(query) {
  return request({
    url: '/shop/report/exportReport',
    method: 'get',
    params: query
  })
}
