'use strict'
const merge = require('webpack-merge')
const prodEnv = require('./prod.env')

module.exports = merge(prodEnv, {
  NODE_ENV: '"development"',
  VUE_APP_BASE_URL:'"http://localhost:8081/shop-app"',
  VUE_ADMIN_BASE_URL:'"/shop-web"',
  VUE_APP_IMG_URL:'"http://localhost:8081/shop-app/profile/getFile?path="',
  VUE_APP_URL:'"/shop-app/"',
  DOMESTIC_URL:'"http://localhost:8089"',
  OVERSEAS_URL:'"http://localhost:8089"',
  SINGAPORE_URL:'"http://localhost:8089"',
  // CURRENCY:'"CNY"',
  // PLATFORM_TYPE:'"CN"'
  CURRENCY:'"HKD"',
  PLATFORM_TYPE:'"HK"'
})
