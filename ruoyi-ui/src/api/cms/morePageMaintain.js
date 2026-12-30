import request from '@/utils/request'

// 提交
export function commitPage(data, key) {
  return request({
    url: '/cms/morePageMaintain/' + key,
    method: 'post',
    data: data
  })
}

// 查詢
export function getPage(currLanguage, key) {
  return request({
    url: '/cms/morePageMaintain/' + key + '_' + currLanguage,
    method: 'get'
  })
}

