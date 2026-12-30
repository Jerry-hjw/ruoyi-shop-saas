// The Vue build version to load with the `import` command
// (runtime-only or standalone) has been set in webpack.base.conf with an alias.
import Vue from 'vue'
import App from './App'
import router from './router'
import axios from 'axios'
import Vant from 'vant';
import VueI18n from 'vue-i18n';
import zh from './i18n/zh.js';
import pt from './i18n/pt.js';
import en from './i18n/en.js';
import store from './store/store'
import { getPlatFormType } from "@/api/api";
import {getToken, setCurrentUrl, getBase} from './utils/auth'
import { Icon } from 'vant'
// 引入英文语言包
import enUS from 'vant/es/locale/lang/en-US';
import zhHK from 'vant/es/locale/lang/zh-HK';
import zhCN from 'vant/es/locale/lang/zh-CN';
import VueClipboard from 'vue-clipboard2'


Vue.config.productionTip = false
Vue.prototype.axios = axios
Vue.prototype.vant = Vant


Vue.use(Vant);
Vue.use(VueI18n)
Vue.use(VueClipboard)
let lang = (navigator.languages && navigator.languages[0]) || navigator.language
const i18n = new VueI18n({
  locale: lang.split('-')[0],
  messages: {
    zh,
    en,
    pt
  },
})

//防多次点击，重复提交
Vue.directive('preventReClick', {
  inserted: function (el, binding) {
    el.addEventListener('click', () => {
      console.log("xxx");
      if (!el.disabled) {
        el.disabled = true
        setTimeout(() => {
          el.disabled = false
        }, binding.value || 3000)
      }
    })
  }
});

// 全局价格过滤器，价格第二位數字替换成*
Vue.filter('productPriceFormat', function(val) {
  if(!val) { return ''}
  const index = val.search(/\d/)
  // val.charAt(index)
  const arr = val.split('')
  arr[index+1] = '*';
  return arr.join('')
});

router.beforeEach((to, from, next) => {
  if(['/'].includes(from.path) && !from.name){
    store.dispatch("updateFirstEntry", true);
  }
  if(['/','/index'].includes(to.path) && to.name === 'index'){
    store.dispatch("updateFirstEntry", false);
  }
  if(['brand'].includes(from.name) && ['productDetails'].includes(to.name)){
    return next()
  }
  if(['productDetails'].includes(from.name) && ['brand'].includes(to.name)){
    return next()
  }
  if(['productDetails'].includes(from.name) && ['login'].includes(to.name) && !getToken() && !to.query.returnUrl){
        return next({
          path: to.path,
          query: {
            ...to.query,
            returnUrl: from.path 
          },
          replace: true
        })  
  }
  var pageWhiteList = ['index', 'forget', 'UpdateTakeDeliveryPassword', 'signUp'
    , 'login', 'classification','brand','warehouse','snapUp','search','ranking','activityDetails'
    ,'allBrand','allActivity','externalLink','protocol','error','commentAll','information'
    ,'informationContent','classifyDetail','searchResult','productDetails']
  if (!pageWhiteList.includes(to.name) && !getToken()) {
    if (from.name == 'login') {
      return next('/')
    } else {
      return next('/login?returnUrl='+to.path)
    }
  }
  if (getToken() && to.name == 'login') {
    return next('/')
  }
  document.body.scrollTop = document.documentElement.scrollTop = 0;
  var platformType = getPlatFormType();
  if(platformType === "HK"){
    document.title = "酒微仓海外商城"
  }else if(platformType === 'SG') {
    document.title = "酒微仓新加坡商城"
  }else{
    document.title = "酒微仓国内商城"
  }
  return next()
})
/* eslint-disable no-new */
new Vue({
  i18n,
  el: '#app',
  router,
  store,
  components: { App },
  template: '<App/>'
})

