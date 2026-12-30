import axios from 'axios'
import {Notify, Dialog} from 'vant'
//import store from '@/store'
import {getToken, setCurrentUrl, getBase, removeToken, setToken} from './auth'
import errorCode from './errorCode'
import {getApiServerUrl, getVersion, uuid} from '../api/api'
import store from '../store/store'

let times = null
axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'
// 创建axios实例
const service = axios.create({
  // axios中请求配置有baseURL选项，表示请求URL公共部分
  // baseURL: getApiServerUrl(),
  // 超时
  timeout: 30000
})
// request拦截器
service.interceptors.request.use(config => {
  // console.log(config)
  if(config.data.head != null){
    var isNoloading = config.data.head.isNoloading;
    if(!isNoloading){
      // console.log("loading:",config)
      store.dispatch('loadingOpen')
    }
  }
  // 是否需要设置 token
  let isToken = (config.headers || {}).isToken === false
  // console.log("token:", getToken())
  if (getToken() && !isToken) {
    config.headers['Authorization'] = 'Bearer ' + getToken() // 让每个请求携带自定义token 请根据实际情况自行修改
  }
  return config
}, error => {
  console.log(error)
  Promise.reject(error)
})

// 响应拦截器
service.interceptors.response.use((res, async = null) => {
    store.dispatch('loadingStop')
    // console.log("res:", res)
    // 未设置状态码则默认成功状态
    const code = res.data.head.code;
    // 获取错误信息
    const msg = errorCode[code] || res.data.head.message || errorCode['default']
    // console.log("code::::::", code)
    if (code == '401') { // 认证失败，无法访问系统资源,token过期或失效，则跳回登录页
      // Notify({
      //   message: msg,
      //   type: 'error'
      // })
      removeToken()
      var url = window.location.href;
      setCurrentUrl(url);
      console.log("getBase::",getBase())
      window.location.href = getBase() + "#/login";
      return Promise.reject(new Error(msg));
    }else if(code == '03'){
      var url = window.location.href;
      setCurrentUrl(url);
      window.location.href = getBase() + "#/index";
      return Promise.reject(new Error(msg));
    } else if (code === 500) {
      Notify({
        message: msg,
        type: 'error'
      })
      return Promise.reject(new Error(msg))
    } else {
      const to = getToken()
      clearTimeout(times)
      if(to){
        times = setTimeout(()=>{setToken(to)},1000)
      }
      return res
    }
  },
  error => {
    ;
    store.dispatch('loadingStop')
    console.log('err' + error)
    if (error == "Network Error") {
      error = "后端接口连接异常";
    } else if (error.includes("timeout")) {
      error = "系统接口请求超时";
    } else if (error.includes("Request failed with status code")) {
      error = "系统接口" + error.substr(error.length - 3) + "异常";
    }
    Notify({
      message: error,
      type: 'error',
      duration: 5 * 1000
    })
    return Promise.reject(error)
  }
)

export default service
