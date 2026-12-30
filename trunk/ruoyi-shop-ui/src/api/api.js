/* *************************************** 后端 api url **************************************** */

//若是开发时需要修改地址，可修改config/dev.env.js对应的配置
var baseUrl = process.env.VUE_APP_BASE_URL;
var imgUrl = process.env.VUE_APP_IMG_URL;
var appUrl = process.env.VUE_APP_URL;
var domesticUrl = process.env.DOMESTIC_URL;
var overseasUrl = process.env.OVERSEAS_URL;
var singaporeUrl = process.env.SINGAPORE_URL;
var currency = process.env.CURRENCY;
var platformType = process.env.PLATFORM_TYPE;

/* *************************************** 后端 api url **************************************** */

export function getApiServerUrl() {
  return baseUrl;
}

export function getEnv() {
  return {
    apiServer: getApiServerUrl()
  }
}

export function getAppEnv() {
  return appUrl;
}

export function getImgUrl() {
  return imgUrl;
}

export function getDomesticUrl() {
  return domesticUrl;
}

export function getOverseasUrl() {
  return overseasUrl;
}

export function getSingaporeUrl() {
  return singaporeUrl;
}

export function getCurrency() {
  return currency;
}

export function getPlatFormType() {
  return platformType;
}

export function uuid() {
  let s = [];
  let hexDigits = "0123456789abcdef";
  for (let i = 0; i < 36; i++) {
    s[i] = hexDigits.substr(Math.floor(Math.random() * 0x10), 1);
  }
  s[14] = "4"; // bits 12-15 of the time_hi_and_version field to 0010
  s[19] = hexDigits.substr((s[19] & 0x3) | 0x8, 1); // bits 6-7 of the clock_seq_hi_and_reserved to 01
  s[8] = s[13] = s[18] = s[23] = "-";

  let uuid = s.join("");
  return uuid;
}

export function getVersion() {
  return "1.0.0";
}
