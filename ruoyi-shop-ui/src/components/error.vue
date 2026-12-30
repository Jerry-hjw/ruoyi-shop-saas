<template>
  <div>
    <van-nav-bar
      class="header"
      title="页面错误"
      left-text="" left-arrow @click-left="back"
    >
    </van-nav-bar>
    <div class="pay-return">
      <van-icon name="clear" />
      <p class="p1"></p>
      <p class="p2">很抱歉,没有找到该页面</p>
      <van-button @click="go('/index')">返回首页</van-button>
    </div>
  </div>

</template>


<script>
import {getCurrency} from "@/api/api";
import {Dialog} from "vant";
import {payOrder,getOrderStatus} from "@/api/shop/placeOrder";

export default {

  name: 'error',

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

