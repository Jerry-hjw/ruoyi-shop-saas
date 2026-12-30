// 获取二级分销商下拉框列表
import request from "@/utils/request";

export function getSalesPointList() {
  return request({
    url: '/shop/salePoint/findAll',
    method: 'get',
  })
}
