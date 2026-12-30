import Big from "big.js";

export function toFixed(value) {
  if(value && value != null){
    return new Big(value).toFixed(2);
  }
  return new Big(0).toFixed(2);
}

