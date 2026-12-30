import request from '@/utils/request'

// 查询参数列表
export function listConfig(query) {
  return request({
    url: '/system/config/list',
    method: 'get',
    params: query
  })
}

// 查询参数详细
export function getConfig(id) {
  return request({
    url: '/system/config/' + id,
    method: 'get'
  })
}

// 根据参数键名查询参数值
export function getConfigKey(configKey) {
  return request({
    url: '/system/config/configKey/' + configKey,
    method: 'get'
  })
}

// 根据参数键名查询参数值(无token验证)
export function getConfigKeyUnverified(configKey) {
  return request({
    url: '/system/config/getConfigKeyUnverified/' + configKey,
    method: 'get'
  })
}

// 新增参数配置
export function addConfig(data) {
  return request({
    url: '/system/config',
    method: 'post',
    data: data
  })
}

// 修改参数配置
export function updateConfig(data) {
  return request({
    url: '/system/config',
    method: 'put',
    data: data
  })
}

// 刪除参数配置
export function delConfig(id) {
  return request({
    url: '/system/config/' + id,
    method: 'delete'
  })
}

// 清理参数缓存
export function clearCache() {
  return request({
    url: '/system/config/clearCache',
    method: 'delete'
  })
}

// 导出参数
export function exportConfig(query) {
  return request({
    url: '/system/config/export',
    method: 'get',
    params: query
  })
}
// 导出参数配置
export function getConfigTypeList() {
  return request({
    url: '/system/config/sysConfigTypeList',
    method: 'get',
  })
}

// 回显数据字典
export function selectSysConfigTypeId(datas, value) {
  var actions = [];
  Object.keys(datas).some((key) => {
    if (datas[key].id == ('' + value)) {
      actions.push(datas[key].configName);
      return true;
    }
  })
  return actions.join('');
}

// 通过参数键名和参数类型键名获取参数值
export function getSysConfigByConfigKey(query) {
  return request({
    url: '/system/config/getSysConfigByConfigKey',
    method: 'get',
    params: query
  })
}

//获取详情数据
export function getConfigDetailsData(id) {
  return request({
    url:'/system/config/details/' + id,
    method:'get',
  })
}

//获取详情数据
export function getConfigValue(configKey) {
  return request({
    url:'/system/config/getConfigValue/' + configKey,
    method:'get',
  })
}


// 通过参数类型键名获取参数值
export function getConfigValueByConfigKey(configKey) {
  return request({
    url: '/system/config/getConfigValueByConfigKey/' + configKey,
    method: 'get',
  })
}
