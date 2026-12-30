<template>
  <div class="layout pay">
    <div class="pay_div">
      <div class="payHeader">
        <i class="el-icon-success icon"></i>
        <div class="">
          <p class="p1">恭喜您</p>
          <template v-if="payType == 3">
            <p class="p2">订单已提交，请尽快汇款并上传凭证</p>
            <p class="p2">公司名称：{{orderConfig.order_company}}</p>
            <p class="p2">开户行：{{orderConfig.order_deposit}}</p>
            <p class="p2">
              <span>账号：{{orderConfig.order_bank_account}}</span>
              <el-button 
                type="primary" 
                size="mini" 
                style="margin-left:10px"
                v-clipboard:copy="'公司名称:' + orderConfig.order_company + '\n' + '开户行:' + orderConfig.order_deposit + '\n' + '账号:' + orderConfig.order_bank_account"
                v-clipboard:success="onCopy"
                v-clipboard:error="onError" 
              >复制</el-button>
            </p>

          </template>
          <template v-else-if="payType == 8">
            <p class="p2">订单已提交，请到店进行支付取货</p>
            <p class="p2">公司名称：{{orderConfig.order_company}}</p>
            <p class="p2">電話：853-2875 5816</p>
            <p class="p2">地址：澳門馬摣度博士大馬路31-55號海景豪園地下C</p>
          </template>
          <template v-else-if="payType == 10">
            <p class="p2">订单已提交，请尽快开具支票并拍照上传</p>
            <p class="p2">支票抬头：酒微倉數字化科技網絡有限公司</p>
          </template>
          <template v-else><p class="p2">本次交易支付成功</p></template>
          <el-button type="primary" @click="go('/user/order')">查看订单列表</el-button>
          <el-button type="primary" @click="go(`/user/uploadRemittanceCertificate?id=${orderId}&warehouseType=${warehouseType}`)" v-if="payType == 3">上传凭证</el-button>
          <el-button type="primary" @click="go(`/user/uploadRemittanceCertificate?id=${orderId}&warehouseType=${warehouseType}`)" v-if="payType == 10">上传支票凭证</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {getConfig} from "@/api/shop/paySuccess";
import { mapState, mapActions, store } from "vuex";
export default {
  name: 'paySuccess',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
      payType : null,
      orderId : null,
      warehouseType : null,
      orderConfig: {}
    }
  },
  async mounted() {
    this.payType = this.$route.query.payType;
    this.orderId = this.$route.query.orderId;
    this.warehouseType = this.$route.query.warehouseType;

    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    async init(){
      this.initOrderConfig()
    },
    async initOrderConfig(){
      const params = {
        warehouse_type:this.warehouseType,
      };
      this.loadingOpen();
      var response = await getConfig(this.warehouseType)
      this.loadingStop();
      if (response.head.code == '00') {
        this.orderConfig = response.body;
      }
    },
    onCopy(){
      this.$notify({
        message: '复制成功',
        type: 'success'
      });
    },
    onError(){
      this.$notify.error({
        message: '复制失败',
      });
    },
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.pay::v-deep{
  padding-top: 30px;
  .pay_div{
    padding: 30px;
    background: #fff;
    border: 1px solid #ddd;
    margin-bottom: 20px;
  }
  .payHeader{
    display: flex;
    padding-bottom: 30px;
    margin-bottom: 30px;
    justify-content: center;
    .icon{
      font-size: 70px;
      color: #3cc56d;
      margin-right: 30px;
      margin-left: -100px;
    }
    .success-header-right{
      font-size: 18px;
      color: #000
    }
    .p1{
      font-size: 24px;
      color: #333;
      margin-bottom: 10px;
    }
    .p2{
      font-size: 14px;
      color: #666;
      margin-bottom: 10px;
    }
  }
}
</style>
