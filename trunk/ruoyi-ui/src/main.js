import Vue from 'vue'

import Cookies from 'js-cookie'

import 'normalize.css/normalize.css' // a modern alternative to CSS resets

import store from './store'
import Element from 'element-ui'
import './assets/styles/element-variables.scss'
import '@/assets/styles/index.scss' // global css
import '@/assets/styles/ruoyi.scss' // ruoyi css
import App from './App'

import permission from './directive/permission'

import './assets/icons' // icon
import './permission' // permission control
import { getDicts } from "@/api/system/dict/data";
import { getConfigKey } from "@/api/system/config";
import { parseTime, resetForm, addDateRange, selectDictLabel, selectDictLabels, download, handleTree, numberFormat  } from "@/utils/ruoyi";
import Pagination from "@/components/Pagination";
//自定义表格工具扩展
import RightToolbar from "@/components/RightToolbar";
import VueI18n from 'vue-i18n';
import zh from './i18n/zh.js';
import pt from './i18n/pt.js';
import en from './i18n/en.js';
import cn from './i18n/cn.js';
import tinymce from '../static/tinymce4.7.5/tinymce.min';
import router from './router';
import VCharts from 'v-charts';
//import preventReClick from '@/utils/preventReClick'; //防多次点击，重复提交

import '@/styles/index.scss' // global css

// 打印
import Print from '@/components/Print/print'
import * as echarts from 'echarts';

// 千分位以及强制保留几位小数
import { toFixeds,formatAmount,priceFormat } from '@/utils/amount'

// 全局方法挂载
Vue.prototype.getDicts = getDicts;
Vue.prototype.getConfigKey = getConfigKey;
Vue.prototype.parseTime = parseTime;
Vue.prototype.resetForm = resetForm;
Vue.prototype.addDateRange = addDateRange;
Vue.prototype.selectDictLabel = selectDictLabel;
Vue.prototype.selectDictLabels = selectDictLabels
Vue.prototype.download = download;
Vue.prototype.handleTree = handleTree;
Vue.prototype.numberFormat = numberFormat;
Vue.prototype.$echarts = echarts;
Vue.prototype.toFixeds = toFixeds
Vue.prototype.formatAmount = formatAmount
Vue.prototype.priceFormat = priceFormat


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
Vue.component('Pagination', Pagination)
Vue.component('RightToolbar', RightToolbar)

Vue.use(permission)
Vue.use(VueI18n)
Vue.use(VCharts)

Vue.use(Print)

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

//防多次点击，重复提交
Vue.directive('preventReClick', {
  inserted: function (el, binding) {
    el.addEventListener('click', () => {
      if (!el.disabled) {
        el.disabled = true
        setTimeout(() => {
          el.disabled = false
        }, binding.value || 3000)
      }
    })
  }
});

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
  tinymce,
  render: h => h(App)
})
