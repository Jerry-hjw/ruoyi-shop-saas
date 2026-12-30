<template>
  <div >
    <van-nav-bar
      class="header"
      title="等待审核"
      left-text="" left-arrow @click-left="go('/personal')"
    />
    <div class="pay-return">
      <van-icon name="checked" />
      <p class="p2">您的申请已提交，请耐心等待审核</p>
      <van-button @click="go('/personal')">返回个人中心</van-button>
    </div>
  </div>

</template>


<script>
import {Dialog} from "vant";
import {payOrder,getOrderStatus} from "@/api/shop/placeOrder";
import {getCurrency} from "@/api/api"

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
    RefreshOrderStatus(){
      getOrderStatus({order_id:this.orderId}).then(response => {
        console.log("getOrderStatus::",response)
        this.orderStatus = response.body;
        if(0 != this.orderStatus){
          this.RefreshOrderStatus();
        }
      });
    },
    go(page) {
      this.$router.push(page);
    },
    index(){
      this.$router.push("index");
    }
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
    color: #3cc56d;
    margin-bottom: 30px;
  }
  .p1{
    font-size: 18px;
    color: #333;
    margin-bottom: 2px;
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

