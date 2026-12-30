import request from '@/utils/request'
export function fetchList(pid,params) {
  return request({
    url:'/shop/stock/list/'+pid,
    method:'get',
    params:params
  })
}

export function listNoSpecByPid(pid) {
  return request({
    url:'/shop/stock/listNoSpecByPid/'+pid,
    method:'get'
  })
}


export function update(pid,data) {
  return request({
    url:'/shop/stock/updateList/'+pid,
    method:'post',
    data:data
  })
}

export function updateNoSpecList(pid,data) {
  return request({
    url:'/shop/stock/updateNoSpecList/'+pid,
    method:'post',
    data:data
  })
}

export function getInfo(id) {
  return request({
    url:'/shop/stock/'+id,
    method:'get',
  })
}

export function checkIsWarehousing(id) {
  return request({
    url:'/shop/stock/checkIsWarehousing/'+id,
    method:'get',
  })
}


