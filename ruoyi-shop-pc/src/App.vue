<template>
  <div id="app">
    <keep-alive>
      <router-view />
    </keep-alive>
    <Loading v-show="loading"></Loading>
    <GoHome />
  </div>
</template>

<script>
import Loading from '@/components/loading'
import GoHome from '@/components/goHome'
import {getMobileUrl} from '@/api/api'
export default  {
  name:  'App',
  components: {
    Loading,
    GoHome
  },
  computed: {
    loading() {
      return this.$store.getters.getLoading;
    },

  },
  data() {
    return {
    }
  },
  async mounted() {
    if (this.isMobile()) {
      // console.log(this.getMobileUrl())
      // window.location.href = 'https://__REDACTED_DOMAIN__/#/'
      window.location.href = this.getMobileUrl()
    }
  },
  methods: {
    getMobileUrl(){
      return getMobileUrl()
    },
    isMobile() {
      let flag = navigator.userAgent.match(/(phone|pad|pod|iPhone|iPod|ios|iPad|Android|Mobile|BlackBerry|IEMobile|MQQBrowser|JUC|Fennec|wOSBrowser|BrowserNG|WebOS|Symbian|Windows Phone)/i)
      return flag;
    },
  }

}
</script>
<style rel="stylesheet/scss" lang="scss">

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
}
body,
html {
  width: 100%;
  height: 100%;
  font-size: 14px;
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
.grayBg{
  width: 100%;
  background: #f6f6f6;
}
.white{
  width: 100%;
  background: #fff;
}
.layout{
  max-width: 1200px;
  width: 100%;
  box-sizing: border-box;
  margin: 0 auto;
}
.margin-b-10{
  margin-bottom: 10px;
}
.margin-b-20{
  margin-bottom: 20px;
}
.margin-b-15{
  margin-bottom: 15px;
}


</style>
