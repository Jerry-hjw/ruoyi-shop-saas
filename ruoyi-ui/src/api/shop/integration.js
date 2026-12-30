import request from '@/utils/request'

export function getIntegrationHistory(params) {
  return request({
    url: '/shop/integration/history',
    method: 'get',
    params: params
  })
}

export function getIntegrationConfig(type) {
  return request({
    url: '/shop/integration/config',
    method: 'get',
    params: {
      type: type
    }
  })
}

// 修改积分配置
export function updateIntegrationConfig(integrationObtainConfig, integrationType) {
  return request({
    url: '/shop/integration/config/' + integrationType,
    method: 'put',
    data: integrationObtainConfig
  })
}

// 修改积分
export function changeIntegration(params) {
  console.log(params)
  return request({
    url: '/shop/integration/change',
    method: 'put',
    data: params
  })
}

// 导出会员明细详情
export function exportIntegrationHistory(query) {
  return request({
    url: '/shop/integration/export',
    method: 'get',
    params: query
  })
}
