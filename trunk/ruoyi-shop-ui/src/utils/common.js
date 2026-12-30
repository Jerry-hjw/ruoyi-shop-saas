import {Decimal} from 'decimal.js';

export function toFixed(value) {
  if(value && value != null){
    return new Decimal(value).toFixed(2,Decimal.ROUND_HALF_UP);
  }
  return new Decimal(0).toFixed(2);
}


// 格式化单支价格
export function formatPrice(obj) {
  if(obj && Object.prototype.toString.call(obj) != '[object Undefined]') {
    if(obj.name.indexOf('箱') != -1) {
      // var reg = /\d+(?=支)(?=支箱)?(?=支整箱)?/g;
      var reg = /\d+/gi;
      var re = obj.name.match(reg);
      // 数量
      var num = Number(re[0]);
      // 会员 或者 活动 单支价格
      var single_price = parseInt(obj.price / num);
      // 零售 单支价格
      var original_price = parseInt(obj.original_price / num);
    }
  }else{
      var num = null;
      var single_price = null;
      var original_price = null;
  }
  return {single_price,original_price, num}
    
}


// 获取地址栏url参数
export function getQueryObject() {
  const url = location.search;
  let theRequest = new Object();
  if(url.indexOf('?') != -1) {
    const str = url.substr(1)
    let strs = str.split('&');
    for (let i = 0; i < strs.length; i++) {
      theRequest[strs[i].split("=")[0]] = strs[i].split("=")[1];
    }
  }
  return theRequest
}
