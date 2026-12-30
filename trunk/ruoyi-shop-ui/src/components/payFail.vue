<template>
  <div>
    <van-nav-bar
      class="header"
      title="支付结果"
      left-text="" left-arrow @click-left="back"
    >
    </van-nav-bar>
    <div class="pay-return">

      <template v-if="+$route.query.type === 1">
        <van-icon name="more" />
        <p class="p1">支付处理中</p>
        <p class="p2">如已支付成功，请刷新页面或联系客服处理</p>
      </template>
      
      <template v-else-if="+$route.query.type === 2">
        <van-icon name="clear" />
        <p class="p1">很抱歉，支付失败</p>
        <p class="p2">订单已超时取消，如已支付成功，请联系客服进行退款操作，订单编号：{{ $route.query.orderSn }}</p>
      </template>

      <template v-else> 
        <van-icon name="clear" />
        <p class="p1">很抱歉,支付失败</p>
        <p class="p2">请重新支付</p>
      </template>

      <van-button @click="go('/order')">查看订单列表</van-button>
    </div>
  </div>

</template>


<script>
import {getCurrency} from "@/api/api";

export default {

  name: 'pay',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      orderStatus:0,
      orderId:null,
      html:null
    }
  },

  computed: {},

  watch: {},

  created() {

  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back () {
      this.$router.back()
    },
    index(){
      this.$router.push("index");
    },
    go(page) {
      this.$router.push(page);
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
.pay-return{
  // height: 100vh;
  // background: #fff;
  padding-top:70px;
  text-align: center;
  /deep/ i{
    font-size: 90px;
    color: #f44336;
    margin-bottom: 30px;
  }
  .p1{
    font-size: 18px;
    color: #333;
    margin-bottom: 3px;
  }
  .p2{
    font-size: 14px;
    color: #666;
    margin-bottom: 30px;
    padding: 0 30px;
  }
  .van-button{
    color: #fff;
    background: @red-color;
    border: none;
    border-radius: 35px;
    height: 35px;
    padding: 0 50px;
  }
}
</style>

