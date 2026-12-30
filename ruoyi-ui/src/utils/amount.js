const MoneyTest = /((^[1-9]\d*)|^0)(\.\d{0,2}){0,1}$/;

// 金额添加千分位
const comdify = function (n) {
    if(!n) return n;
    let str = n.split('.');
    let re = /\d{1,3}(?=(\d{3})+$)/g;
    let n1 = str[0].replace(re, "$&,");
    return str.length > 1 && str[1] ? `${n1}.${str[1]}` : `${n1}.00`;
};
//去除千分位中的‘，’
const delcommafy = function (num){
    if(!num) return num;
    num = num.toString();
    num = num.replace(/,/gi, '');
    return num;
};
const valdateFn = function (rule,val,cb) {
    setTimeout(() => {
        if(val) {
            let inputVal = delcommafy(val);
            if (rule.test(inputVal)) {
                cb()
            } else {
                cb('只能是数字金额,最多两位小数')
            }
        }
        cb()
    })
}
// 验证金额数字可以为负数
const moneyValid = function (rule,val,cb) {
    valdateFn(/((^-?[1-9]\d*)|^-?0)(\.\d{0,2}){0,1}$/,val,cb);
};
// 验证金额数字不可以为负数
const moneyNValid = function (rule,val,cb) {
    valdateFn(MoneyTest,val,cb);
};

// 获取输入框的值
export const getInputValue = function (el) {
    let inputVal = el.target.value || '';
    return comdify(delcommafy(inputVal));
};

// 千分位展示 ,
export const priceFormat = function(val) {
    if(val) {
        var str = val.toString();
        // var reg = str.indexOf(".") > -1 ? /(\d)(?=(\d{3})+\.)/g : /(\d)(?=(?:\d{3})+$)/g;
        // return str.replace(/\B(?=(\d{3})+(?!\d))/g, ',');
        //数字千分位逗号分割
        let c = (str.indexOf('.') !== -1) ? val.toLocaleString() : val.toString().replace(/(\d)(?=(?:\d{3})+$)/g, '$1,');
        if(c.indexOf('.') == -1) {
            c = c + '.00'
        }
        // console.log('c',c)
        return c
    }
    if(val == 0 || !val) {
        return '0.00'
    }
    return null

}

// 强制保留几位小数，不足补0 (如果直接用toFixed方法无效)
export const toFixeds = function(val, pre) {
    // console.log(Object.prototype.toString.call(val) + '\n');
    if(Object.prototype.toString.call(val) == '[object Null]') {
       return '0.000000';
    }
    const num = parseFloat(val);
    // eslint-disable-next-line no-restricted-globals
    if (isNaN(num)) {
      return '0.000000';
    }


    /* if(num === 1) {
      return null
    } */
    const p = 10 ** pre;
    const value = num * p;
    let f = (Math.round(value) / p).toString();
    let rs = f.indexOf('.');
    if (rs < 0) {
      rs = f.length;
      f += '.';
    }
    while (f.length <= rs + pre) {
      f += '0';
    }
    return f;
}

// 千分位以及两位小数的显示
export const formatAmount = num => {
    // if (num > 0) {
      num = String(num).split(".");
      let znum = (num[0] || 0).toString(), result = '';
      while (znum.length > 3) {
        result = ',' + znum.slice(-3) + result;
        znum = znum.slice(0, znum.length - 3);
      }
      if (znum) {
        result = znum + result;
      }

      let fnum = num[1]
      if (fnum) {
        if (fnum.length == 1) {
          fnum = fnum + "0";
        }
      } else {
        fnum = '00';
      }
      return result + '.' + fnum
    /* }
    return '' */
}

import { getPool,listPool } from "@/api/erp/capitalPool";


/*
获取实现更新的转出账号项
params:
    id: 项目的id,
    form: 需要更新的form对象
    type: 是否是 多个下拉框
*/
export const handleSelectOne = async (id,form = {},type = true) => {
    // const {data} = await getPool(id) //getPool api借口有数据不足
   const {rows} = await listPool()
   const data = rows.filter(v => v.id === id)[0]
    if(type) {
        form.fromAccountId = data.id
       // form.fromAccountNo = data.accountId
        form.fromAccountName = data.accountName
       // form.fromBankName = data.bankName
        form.fromBalance = data.balance
        form.currencyFrom = data.currency
        // 先清空转入账号名称、转入银行名称、银行账号
        delete form.toAccountName   //转入账号名称
        delete form.toAccountNo //转入账号编号
       // delete form.toBankName  //转入银行名称
        delete form.toAccountId //转入账号id
        delete form.toBalance   //转入账号余额
    }else{
        form.bankName = data.bankName;  //银行名称
        form.accountNo = data.accountId;   //账号id
        form.accountId = data.id;   //账号id
        form.accountName = data.accountName //账号名称
        form.currency = data.currency //币别
        form.balance = data.balance //可用余额

    }


}

// 获取实现更新的转入账号项
export const handleSelectTwo = async (id, form ={},type=true) => {
    //  const { data } = await getPool(id)
  const {rows} = await listPool()
  const data = rows.filter(v => v.id === id)[0]
  form.toAccountId = data.id;
  // form.toAccountNo = data.accountId
  // form.toAccountName = data.accountName
  form.toBankName = data.bankName
  form.toBalance = data.balance
  if (type) {
    form.currencyTo = data.currency
  }else{
    form.currency = data.currency
  }

}


export const getBalanceById = async (id, form ={}) => {
  //  const { data } = await getPool(id)
  const {rows} = await listPool()
  const data = rows.filter(v => v.id === id)[0]
  form.balance = data.balance

}
