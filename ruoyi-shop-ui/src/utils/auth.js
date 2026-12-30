import Cookies from 'js-cookie'

const TokenKey = 'Shop-Token'

const TokenTime = 'Shop-Token-time'

const Language = 'language'

const StreetId = 'streetId'

const CartIds = 'cartIds'

const currentUrl = "/index";

export function getToken() {
  return Cookies.get(TokenKey)
}
import { logout } from "@/api/shop/login"
let timer2 = null, num = 1 * 60 * 60 * 1000 //失效时间是几小时
export function setToken(token) {
  let time= new Date(new Date().getTime() + num);
  clearTimeout(timer2)
  timer2 = setTimeout(()=>{logout().then(response => {
    removeToken()
      var url = window.location.href;
      setCurrentUrl(url);
      window.location.href = getBase() + "#/login";
      clearTimeout(timer2)
  })},num)
  Cookies.set(TokenTime, time.getTime(), {expires: time})
  return Cookies.set(TokenKey, token, {expires: time})
}
const expiresTime = Cookies.get(TokenTime)
if(expiresTime && (expiresTime - new Date().getTime() > 0)){
  timer2 = setTimeout(()=>{logout().then(response => {
      removeToken()
      var url = window.location.href;
      setCurrentUrl(url);
      window.location.href = getBase() + "#/login";
      clearTimeout(timer2)
  })}, expiresTime - new Date().getTime())
}


export function removeToken() {
  return Cookies.remove(TokenKey)
}

export function getLanguageCookie() {
  return Cookies.get(Language)
}

export function setLanguageCookie(language) {
  return Cookies.set(Language, language)
}

export function removeLanguageCookie() {
  return Cookies.remove(Language)
}

export function getStreetIdCookie() {
  return Cookies.get(StreetId)
}

export function setStreetIdCookie(streetId) {
  return Cookies.set(StreetId, streetId)
}

export function removeStreetIdCookie() {
  return Cookies.remove(StreetId)
}

export function setCartIdsCookie(cartIds) {
  return Cookies.set(CartIds,cartIds)
}

export function getCartIdsCookie() {
  return Cookies.get(CartIds)
}

export function removeCartIdsCookie() {
  return Cookies.remove(CartIds)
}

export function setCurrentUrl(url) {
  return Cookies.set(currentUrl,url)
}

export function getCurrentUrl() {
  return Cookies.get(currentUrl)
}

export function getBase() {
  let pn=location.pathname.split("");
  let index=[];
  pn.forEach((item,ind)=>{
    if(item== "/"){
      index.push(ind)
    }
  })
  if(index.length==1){
    return "/"
  }else{
    return pn.slice(0,index[1]+1).join("");
  }
}
