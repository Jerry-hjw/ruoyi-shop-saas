<template>
  <div class="notice" v-if="notice">
    <div class="text">
      <h1 class="alert_h1">酒微仓商城公告</h1>
      <p class="alert_p1">尊敬的顾客：</p>
      <p class="alert_p2">感谢您一直以来对酒微仓的关注和支持。为了进一步提升酒微仓商城购物服务体验，酒微仓商城进行了全面的改版升级，在新版商城试运行期间，可能会对您的访问造成影响，由此给大家带来的不便，敬请谅解！</p>
      <p class="alert_p3">酒微仓数字化科技网络有限公司</p>
      <p class="alert_p3">酒微仓（珠海）网络科技有限公司</p>
      <p class="alert_p3">2021年7月14日</p>
      <el-button type="primary" @click="confirmNotice">确认</el-button>
    </div>
  </div>
</template>

<script>

export default {
  name: 'demo',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      notice:false
    }
  },
  async mounted() {
    if(!localStorage.getItem('indexNotice')){
      this.notice = true
    }
  },
  methods: {
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    confirmNotice(){
      localStorage.setItem('indexNotice', true);
      this.notice = false
    }
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.notice{
  background: rgba($color: #000000, $alpha: .5);
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
  .text{
    background: #fff;
    width: 320px;
    padding: 20px 20px 20px;
    background-image: url(~@/assets/icons/logo4.png);
    background-repeat: no-repeat;
    background-position: center center;
    background-size: 50% auto;
    border-radius: 20px;
  }
  .alert_h1{
    color: #ff0000;
    margin-bottom: 10px;
    font-size: 16px;
    font-weight: bold;
    text-align: center;
  }
  .alert_p1{
    text-align: left;
    color: #333;
    font-size: 14px;
    margin-bottom: 5px;
  }
  .alert_p2{
    text-align: justify;
    color: #333;
    font-size: 14px;
    text-indent: 2em;
    margin-bottom: 10px;
    line-height: 20px;
  }
  .alert_p3{
    text-align: right;
    color: #333;
    font-size: 14px;
    margin-bottom: 2px;
  }
  .el-button{
    width: 100%;
    margin-top: 50px;
  }
}
</style>
