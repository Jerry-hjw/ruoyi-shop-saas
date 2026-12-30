import request from '@/utils/request'
export function getWebIndexData(startDate,endDate) {
  const data = {
    startDate,
    endDate
  }
  // console.log("getWebIndexData:" + JSON.stringify(data));
  return request({
    url: '/shop/index/getWebIndexData',
    method: 'get',
    params: data
  })
}

export function getOrderStatistics(startDate,endDate) {
  const data = {
    startDate,
    endDate
  }
  return request({
    url: '/shop/index/getOrderStatistics',
    method: 'get',
    params: data
  })
}
