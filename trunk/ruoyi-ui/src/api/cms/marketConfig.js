import request from '@/utils/request'

// 修改狀態：開啟與關閉
export function changeSwitchStatus(data, key) {
  return request({
    url: '/cms/marketConfig/' + key,
    method: 'post',
    data: data
  })
}

// 查詢
export function getPage() {
  return request({
    url: '/cms/marketConfig/list',
    method: 'get'
  })
}

// 修改默認單位
export function changeDefaultUnit(key) {
  return request({
    url: '/cms/marketConfig/changeDefaultUnit/' + key,
    method: 'post'
  })
}
