import request from '@/utils/request'
export function getEmailSetting() {
  return request({
    url:'/shop/emailSetting/list/',
    method:'get',
  })
}

export function updateEmailSetting(data) {
  return request({
    url:'/shop/emailSetting',
    method:'put',
    data:data
  })
}
