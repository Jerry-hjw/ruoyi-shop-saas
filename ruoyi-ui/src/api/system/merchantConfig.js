import request from '@/utils/request'

// 查询参数配置列表
export function getMerchantConfigList(query) {
  return request({
    url: '/system/merchantConfig/list',
    method: 'get',
    params: query
  })
}

// 查询参数配置详细
export function getMerchantConfig(id) {
  return request({
    url: '/system/merchantConfig/' + id,
    method: 'get'
  })
}

// 新增参数配置
export function addMerchantConfig(data) {
  return request({
    url: '/system/merchantConfig',
    method: 'post',
    data: data
  })
}

// 修改参数配置
export function updateMerchantConfig(data) {
  return request({
    url: '/system/merchantConfig',
    method: 'put',
    data: data
  })
}

// 刪除参数配置
export function delMerchantConfig(id) {
  return request({
    url: '/system/merchantConfig/' + id,
    method: 'delete'
  })
}

// 生成SQL
export function sqlGenerate(data) {
  return request({
    url: '/system/merchantConfig/sqlGenerate',
    method: 'post',
    data: data
  })
}

// 检查域名是否合法
export function checkDomainName(domainName) {
  return request({
    url: '/system/merchantConfig/checkDomainName/' + domainName,
    method: 'get'
  })
}