import request from '@/utils/request'
export function getEmailSetting() {
  return request({
    url:'/erp/emailSetting/list/',
    method:'get',
  })
}

export function updateEmailSetting(data) {
  return request({
    url:'/erp/emailSetting',
    method:'put',
    data:data
  })
}
