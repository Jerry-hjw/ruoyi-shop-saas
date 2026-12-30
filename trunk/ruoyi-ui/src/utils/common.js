import {Decimal} from 'decimal.js';

export function toFixed(value,num) {
  var d = 2;
  if(num != null){
    d = num;
  }
  if(value && value != null){
    return new Decimal(value).toFixed(d,Decimal.ROUND_HALF_UP);
  }
  return new Decimal(0).toFixed(d);
}

