import Vue from 'vue'

import Cookies from 'js-cookie'

import 'normalize.css/normalize.css' // a modern alternative to CSS resets

import store from './store/store'
import Element from 'element-ui'
import zhLocale from 'element-ui/lib/locale/lang/zh-CN'
import './assets/styles/element-variables.scss'
import '@/assets/styles/index.scss' // global css
import '@/assets/styles/ruoyi.scss' // ruoyi css
import App from './App'

import './assets/icons' // icon
//自定义表格工具扩展
import VueI18n from 'vue-i18n';
import zh from './i18n/zh.js';
import pt from './i18n/pt.js';
import en from './i18n/en.js';
import cn from './i18n/cn.js';
// import tinymce from '../static/tinymce4.7.5/tinymce.min';
import router from './router'
// import VCharts from 'v-charts'

import '@/styles/index.scss' // global css

import getImg from './utils/getImg'

import VueClipboard from 'vue-clipboard2'

import { getToken, setCurrentUrl, getBase } from './utils/auth'
import { getShopType} from "./api/api";

// 全局方法挂载



Vue.prototype.msgSuccess = function (msg) {
  this.$message({ showClose: true, message: msg, type: "success" });
}

Vue.prototype.msgError = function (msg) {
  this.$message({ showClose: true, message: msg, type: "error" });
}

Vue.prototype.msgInfo = function (msg) {
  this.$message.info(msg);
}

// 全局组件挂载
Vue.filter('getImg', getImg)
Vue.use(Element, { zhLocale })
Vue.use(VueI18n)
Vue.use(VueClipboard)
// Vue.use(VCharts)

let lang = (navigator.languages && navigator.languages[0]) || navigator.language
const i18n = new VueI18n({
  locale: lang.split('-')[0],
  messages: {
    cn,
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

router.beforeEach((to, from, next) => {
  // if(['/'].includes(from.path) && !from.name){
  //   store.dispatch("updateFirstEntry", true);
  // }
  // if(['/','/index'].includes(to.path) && to.name === 'index'){
  //   store.dispatch("updateFirstEntry", false);
  // }
  // if(['brand'].includes(from.name) && ['productDetails'].includes(to.name)){
  //   return next()
  // }
  // if(['productDetails'].includes(from.name) && ['brand'].includes(to.name)){
  //   return next()
  // }
  var pageWhiteList = ['Index', 'Forget', 'UpdateTakeDeliveryPassword', 'Register'
    , 'Login', 'Brand', 'ProductDetails', 'ProductDetailsActivity'
    ,'ProductDetailsSeckill','SnapUp','Search','ActivityDetails'
    ,'AllBrand','AllActivity','ExternalLink','ShoppingProcess','Information'
    , 'InformationContent']
  if (!pageWhiteList.includes(to.name) && !getToken()) {
    if (from.name == 'login') {
      return next('/')
    } else {
      return next('/login?returnUrl='+to.path)
    }
  }
  // if (getToken() && to.name == 'login') {
  //   return next('/')
  // }
  // document.body.scrollTop = document.documentElement.scrollTop = 0;
  // var shopType = getShopType();
  // if(shopType === "HK"){
  //   document.title = "酒微仓境外商城"
  // }else{
  //   document.title = "酒微仓国内商城"
  // }
  document.body.scrollTop = document.documentElement.scrollTop = 0;
  var shopType = getShopType();
  if(shopType === "HK"){
    document.title = "酒微仓海外商城"
  }else if(shopType === 'SG') {
    document.title = "酒微仓新加坡商城"
  }else{
    document.title = "酒微仓国内商城"
  }
  return next()
})

/**
 * If you don't want to use mock-server
 * you want to use MockJs for mock api
 * you can execute: mockXHR()
 *
 * Currently MockJs will be used in the production environment,
 * please remove it before going online! ! !
 */

// 设置不可以通过按下 ESC 关闭 Dialog
Element.Dialog.props.closeOnPressEscape.default=false;
// 设置不可以通过点击 modal 关闭 Dialog
Element.Dialog.props.closeOnClickModal.default=false;
// 设置列排序
// Element.TableColumn.props.sortable.default=false;

Vue.use(Element, {
  size: Cookies.get('size') || 'medium', // set element-ui default size
  i18n: (key, value) => i18n.t(key, value)
})

Vue.config.productionTip = false

new Vue({
  i18n,
  el: '#app',
  router,
  store,
  // tinymce,
  render: h => h(App)
})
