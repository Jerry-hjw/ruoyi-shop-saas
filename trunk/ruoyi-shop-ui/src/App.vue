<template>
  <div id="app" class="allH">
    <keep-alive>
      <router-view v-if="$route.meta.keepAlive"/>
    </keep-alive>
    <router-view v-if="!$route.meta.keepAlive"/>
   <Loading v-show="loading"></Loading>
   <GoHome />
  </div>
</template>

<script>
import {mapState} from 'vuex'
import Loading from './loading/loading'
import GoHome from "@/components/goHome"
export default {
  name: 'App',
  computed: {
    loading() {
      return this.$store.getters.getLoading;
    },
  },
  components: {
    Loading,
    GoHome
  }
}
</script>

<style lang="less">
@import "./global.less";

input[type="submit"],
input[type="reset"],
input[type="button"],
button {
  -webkit-appearance: none;
  border-radius: 0;
}

body,
button,
dd,
dl,
dt,
fieldset,
form,
h1,
h2,
h3,
h4,
h5,
h6,
hr,
input,
legend,
li,
ol,
p,
pre,
td,
textarea,
th,
ul,
img {
  padding: 0;
  margin: 0;
  /* font-family: "arial", "Microsoft YaHei"; */
  font-size: 14px;
}

body,
button,
dd,
dl,
dt,
fieldset,
form,
h1,
h2,
h3,
h4,
h5,
h6,
hr,
legend,
li,
ol,
p,
pre,
td,
th,
ul,
div {
  -webkit-touch-callout: text; /*系统默认菜单被禁用*/
  -webkit-user-select: text; /*webkit浏览器*/
  -khtml-user-select: text; /*早期浏览器*/
  -moz-user-select: text; /*火狐*/
  -ms-user-select: text; /*IE10*/
  user-select: text;
  box-sizing: border-box;
}

input {
  outline: none;
}

a {
  text-decoration: none;
  color: #333;
}

li {
  list-style: none;
}

html,
body {
  width: 100%;
  min-height: 100vh;
  position: relative;
}

.swal2-modal {
  max-width: 80%;
}

input::-webkit-input-placeholder {
  /* WebKit browsers */
  color: #999;
}

input:-moz-placeholder {
  /* Mozilla Firefox 4 to 18 */
  color: #999;
}

input::-moz-placeholder {
  /* Mozilla Firefox 19+ */
  color: #999;
}

input:-ms-input-placeholder {
  /* Internet Explorer 10+ */
  color: #999;
}

.flexContainer {
  display: flex;
}

.flexAuto {
  flex: 1;
}

.flexCenter {
  justify-content: center;
  align-items: center;
}

.flexWrap {
  --webkit-flex-wrap: wrap;
  flex-wrap: wrap;
}

.flexBetween {
  justify-content: space-between;
}

.flexColumn {
  flex-direction: column;
}

body {
  max-width: 750px;
  margin: 0 auto;
}

.bg {
  background-color: @bg-color;
}

.padding10 {
  padding: 10px;
}

.allContainer {
  width: 100%;
  height: 100%;
  padding-top: 46px;
  padding-bottom: 50px;
}

.allContainerButton {
  padding-bottom: 50px;
}

.dangImg img {
  width: 100%;
  height: 100%;
}

.allH {
  min-height: 100vh;
}

input:focus,
select:focus {
  outline: none;
}

::-webkit-input-placeholder {
  /* WebKit browsers */
  color: #ccc;
}

::-moz-placeholder {
  /* Mozilla Firefox 19+ */
  color: #ccc;
}

:-ms-input-placeholder {
  /* Internet Explorer 10+ */
  color: #ccc;
}

.van-nav-bar {
  background: @red-color;

  .van-nav-bar__title {
    font-size: 16px;
    color: #fff;
  }

  .i_search {
    width: 20px;
    height: 20px;
    background-image: url("~@/assets/icon/icon_search2.png");
    background-size: contain;
    background-position: center center;
    margin-left: 15px;
  }
}

.van-nav-bar .van-icon {
  color: #fff;
}

.van-hairline--bottom::after {
  border: 0px;
}

.chat img {
  height: 20px;
}

.cart-header-right {
  color: #fff;
}

.sale-container {
  position: relative;
}

.saleStop {
  position: absolute;
  width: 100%;
  height: 100%;
  background: rgba(108, 108, 108, 0.7);
  top: 0;
  left: 0;
  z-index: 1;
  display: flex;
  justify-content: center;
  align-items: center;

  img {
    position: static !important;
    width: 50% !important;
    background: none !important;
  }
}
.customerService{
  bottom: 70px;
  right: 15px;
  background: #fff;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-image: url('~@/assets/icon/icon_customerService.png');
  position: fixed;
  background-size: 75%;
  background-repeat: no-repeat;
  background-position: center;
  box-shadow: -1px -1px 5px #ddd;
  z-index: 2;
}
.cart .customerService{
  bottom: 120px;
}
@media screen and (min-width: 768px) {
  ::-webkit-scrollbar {
    width: 7px;
    height: 7px;
    background-color: transparent;
  }

  /*定义滚动条轨道 内阴影+圆角*/
  ::-webkit-scrollbar-track {
    border-radius: 10px;
    background-color: transparent;
  }

  /*定义滑块 内阴影+圆角*/
  ::-webkit-scrollbar-thumb {
    border-radius: 10px;
    background-color: @red-color2;
  }
}
</style>
