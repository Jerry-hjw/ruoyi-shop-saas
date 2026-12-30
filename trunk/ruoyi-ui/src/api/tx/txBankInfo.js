import request from '@/utils/request'

//银行信息
export function listOptions(query) {
  return request({
    url: '/tx/bankInfo/list',
    method: 'get',
    params: query
  })
}
