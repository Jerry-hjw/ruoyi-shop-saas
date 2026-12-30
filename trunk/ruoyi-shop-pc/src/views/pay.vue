<template>
  <div class="layout pay">
    <div class="border pay_top">
      <div class="p1">
        <i></i>
        订单提交成功，现在只差最后一步啦！
      </div>
      <div class="p2">
        请您在提交订单后
        <div class="span">
          <OrderCountDown
            :time="time"
            @timeArrival="timeArrival"
          />
        </div>完成支付，否则订单会自动取消！
      </div>
      <div class="bottom">
        <div class="left">
          <p class="p3" v-for="item in orderDetail.get_order_list_product_models"> {{item.name}} * {{item.count}}<span>({{getCurrency()}}{{item.price}})</span></p>
          <!-- <p class="p3">总共金额:<span>{{getCurrency()}}{{orderObj.pay_price}}</span></p> -->
          <template v-if="warehouseType != 2">
            <p class="p3">收货信息：{{orderDetail.address}}</p>
            <p class="p3">收货人：{{orderDetail.receiver_name}}，手机：{{orderDetail.receiver_phone}}</p>
          </template>
        </div>
        <div class="right" @click="go('/user/order/detail?id='+orderId)">
          我的订单>
        </div>
      </div>
    </div>
    <div class="border pay_ul">
      <div class="amount-p">
        <p class="p1">
          支付金额：
          <span class="span" v-if="orderObj.pay_price">
          {{getCurrency()}} {{orderObj.pay_price}}
        </span>
        </p>
        <template v-if="showChargeAmount">
          <p class="p1">
          手续费：
            <span class="span">
              {{getCurrency()}} {{this.chargeAmount}}
            </span>
          </p>
        </template>
        <template v-if="showChargeAmount">
          <p class="p1">
            合计金额：
            <span class="span">
              {{getCurrency()}} {{this.totalAmount}}
            </span>
          </p>
        </template>

      </div>

      <div class="pay_li chargeAmountCss" v-if="payType && payType.alipay">
        <el-radio v-model="isPayType" label="1"  @input="handleInput">
          <img src="~@/assets/icons/icon_pay_alipay.png" alt="">
        </el-radio>
        <template v-if="payType.alipay.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>
      <div class="pay_li chargeAmountCss" v-if="payType&&payType.wechat">
        <el-radio v-model="isPayType" label="2"  @input="handleInput">
          <img src="~@/assets/icons/icon_pay_wechat.png" alt="">
        </el-radio>
        <template v-if="payType.wechat.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>

      <div class="pay_li chargeAmountCss" v-if="payType&&payType.umf_desk">
        <el-radio v-model="isPayType" label="4"  @input="handleInput">
          <img src="~@/assets/icons/ldzf_syt.png" alt="">
        </el-radio>
        <template v-if="payType.umf_desk.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>


      <div class="pay_li chargeAmountCss" v-if="payType&&payType.umf_bank_card">
        <el-radio v-model="isPayType" label="6"
                  :disabled="payType.umf_bank_card.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_bank_card.maxlimit)?true:false"
                  @input="handleInput"
        >
          <div class="paylimit">
            <img src="~@/assets/icons/ldzf_xszf.png" alt="">
            <span class="limit-text"
                  v-if="payType.umf_bank_card.maxlimit>0">
            {{ payLimniName }}{{ payType.umf_bank_card.maxlimit.toFixed(2) }} {{ getCurrency() }}
            </span>
          </div>
        </el-radio>
        <template v-if="payType.umf_bank_card.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>


      <div class="pay_li chargeAmountCss" v-if="payType&&payType.ums_dh_bank_pay">
        <el-radio v-model="isPayType" label="22"
                  :disabled="payType.ums_dh_bank_pay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.ums_dh_bank_pay.maxlimit)?true:false"
                  @input="handleInput"
        >
          <div class="paylimit">
            <img src="~@/assets/icons/ums_bank.png" alt="">
            <span class="limit-text"
                  v-if="payType.ums_dh_bank_pay.maxlimit>0">
            {{ payLimniName }}{{ payType.ums_dh_bank_pay.maxlimit.toFixed(2) }} {{ getCurrency() }}
            </span>
          </div>
        </el-radio>
        <template v-if="payType.ums_dh_bank_pay.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>

      <div class="pay_li chargeAmountCss" v-if="payType&&payType.easylink">
        <el-radio v-model="isPayType" label="7"  @input="handleInput" >
          <img src="~@/assets/icons/icon_pay_unionpay.png" alt="">
        </el-radio>
        <template v-if="payType.easylink.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>
      <div class="pay_li chargeAmountCss" v-if="orderObj.pay_price" >
        <el-radio v-model="isPayType" label="3" v-if="payType.bank &&  orderObj.pay_price >= bankMaxAmount" @input="handleInput">
          <img src="~@/assets/icons/icon_pay_bank.png" alt="">
        </el-radio>
        <template v-if="payType.bank.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>
      <div class="pay_li chargeAmountCss" v-if="payType&&payType.cash">
        <el-radio v-model="isPayType" label="8"  @input="handleInput">
          <img src="~@/assets/icons/icon_pay_cash.png" alt="">
        </el-radio>
        <template v-if="payType.cash.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>
      <div class="pay_li chargeAmountCss" v-if="payType&&payType.cheque">
        <el-radio v-model="isPayType" label="10"  @input="handleInput">
          <img src="~@/assets/icons/icon_pay_check.png" alt="">
        </el-radio>
        <template v-if="payType.cheque.enabled_charge"> <p style="color: red;margin-left: 15px">需要支付手续费</p></template>
      </div>

      <div class="pay_li">
        <el-button type="primary" @click="pay">去支付</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import {payOrder, submitOrder,getPayType,queryOrder} from "@/api/shop/placeOrder";
import {getOrderDetail} from "@/api/shop/order";
import {getSysConfig} from "@/api/shop/common";
import OrderCountDown from "@/components/orderCountDown";
import Big from "big.js";
import { getImgUrl,getShopType, getCurrency } from "@/api/api"
import { mapState, mapActions, store } from "vuex";
import {updateOrderChargeAmount} from "../api/shop/order";

export default {
  name: 'pay',
  props: [],
  components: {
    OrderCountDown
  },
  computed: {
  },
  data() {
    return {
      isPayType:null,
      bankMaxAmount:0,
      warehouseType:null,
      orderId:null,
      payType:[],
      outOrderId:null,
      isPay:false,
      orderObj : {},
      bankLimit : null,
      time : null,
      orderDetail:{},
      payLimniName:'限額：',
      showChargeAmount:false,
      chargeAmount:0,
      totalAmount:0,
    }
  },
  async mounted() {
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
    getCurrency(){
      return getCurrency()
    },
    getBig(n) {
      return new Big(n||0);
    },
    async init(){
      this.warehouseType = this.$route.query.warehouseType
      this.orderId = this.$route.query.orderId
      await this.getBankLimitAmount();
      await this.initPay();
      if(this.isPay){
        await this.submitOrder();
      }
      this.getOrderDetail()

    },
    async getBankLimitAmount(){
      const params = {
        key:'bank.transfer.limit.amount',
      };
      this.loadingOpen();
      var response = await getSysConfig(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.bankMaxAmount = parseInt(response.body.value);
      }
    },
    async initPay(){

      if(this.getCurrency().indexOf("CNY")>-1) {
        this.payLimniName="限额："
      }
      var type = this.$route.params.type;
      if(!this.orderId && type!=1){
        this.go('/user/order?type=1')
      }else{
        const params = {
          warehouse_type:this.warehouseType,
          id:this.orderId
        };
        this.isPay = true;
        this.loadingOpen();
        var response = await getPayType(params)
        this.loadingStop();
        if (response.head.code == '00') {
          console.log('resp',response)
          this.payType = response.body.pay_type;
          this.outOrderId = response.body.out_order_id;
        }
      }
    },

    getPayTypeObj(value){
      if (this.payType != null && value !=null) {
        let payTypeId =this.radioToId(+value)
        let values = Object.values(this.payType)
        if (payTypeId && values && values.length > 0) {
          return  values.filter(item=>item.id==payTypeId)[0]
        }
      }
    },

    handleInput(){
      const payTypeObj = this.getPayTypeObj(this.isPayType)
      console.log('payTypeObj',payTypeObj)
      if (payTypeObj.enabled_charge) {
        this.showChargeAmount = true
        this.chargeAmount = (this.orderObj.pay_price * payTypeObj.charge_percent).toFixed(2)
        this.totalAmount = (this.orderObj.pay_price + this.orderObj.pay_price * payTypeObj.charge_percent).toFixed(2)
        console.log('chargeAmount',this.chargeAmount)
      }else{
        this.chargeAmount = 0
        this.totalAmount = 0
        this.showChargeAmount = false
      }

    },
    radioToId(value){
      const platForm = this.getPlatForm()
      if (platForm == "HK") {
        switch (value){
          case 10:
            return 9
          case 15:
            return 10
          default :
            return value
        }
      }else if(platForm == "CN"){
        switch (value){
          case 10:
            return 9
          case 20:
            return 10
          case 22:
            return 12
          default :
            return value
        }
      }else{
        switch (value){
          case 10:
            return 9
          default :
            return value
        }
      }

    },

    async submitOrder(){
      const params = {
        order_id:this.orderId
      };
      this.loadingOpen();
      var response = await submitOrder(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.orderObj = response.body;
        this.bankLimit = response.body.bank_limit;
        this.time = response.body.time;
        this.orderId = response.body.order_id
        this.$router.push({ query: { ...this.$route.query, orderId: response.body.order_id } });
      }else{
        this.$notify({
          message: response.head.message,
          type: 'warning'
        })
        this.$router.push('/payFail')
      }
    },
    async getOrderDetail(){
      const params = {
        id:this.orderId
      };
      this.loadingOpen();
      var response = await getOrderDetail(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.orderDetail = response.body;
      }
    },
    timeArrival(){
      this.$alert('订单已超时', {
        confirmButtonText: '确定',
        callback: action => {
          this.$router.push('/user/order?type=1')
        }
      });

    },

    async pay(){
      var that = this
      if(this.isPayType == null){
        this.$notify({
          message: '请选择支付方式',
          type: 'warning'
        });
        return ;
      }
      const payTypeObj = this.getPayTypeObj(this.isPayType)
      if (payTypeObj.enabled_charge) {
        this.$confirm(`本次支付需要收取额外的手续费：</br><p style="color: red">${this.chargeAmount} ${this.getCurrency()}</p>是否继续支付？`,
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
            dangerouslyUseHTMLString: true,
            center: true
        }).then(() => {
            this.continuePay();
          })
          .catch(() => {
          });

      }else{
        this.continuePay()
      }
    },
    async queryOrder(){
      const params = {
        order_id:this.orderId
      };
      this.loadingOpen();
      var response = await queryOrder(params)
      this.loadingStop();
      if(response.head.code === "00"){
        let payTypeId = this.radioToId(+this.isPayType)
        const data ={
          id:this.orderObj.order_id,
          charge_amount:this.chargeAmount,
          pay_type:payTypeId
        }
        updateOrderChargeAmount(data).then(response=>{
          if(response.head.code == '00') {
            this.payUrl();
          }else{
            this.$alert(response.head.message, {
              confirmButtonText: '确定'
            })
            return
          }
        })
       // this.payUrl();
      }else{
        this.$alert('当前订单已支付，请勿重复提交', {
          confirmButtonText: '确定',
          callback: action => {
            this.$router.push('/user/order?type=1')
          }
        });
      }
    },
    getPlatForm(){
      return getShopType();
    },

    continuePay(){
      if(this.outOrderId!= null){
        this.$confirm('请确保该订单没有支付，如果已支付，请勿重复支付', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.queryOrder()
        }).catch(() => {
        });
      }else{
        let payTypeId = this.radioToId(+this.isPayType)
        const data ={
          id:this.orderObj.order_id,
          charge_amount:this.chargeAmount,
          pay_type:payTypeId
        }
        updateOrderChargeAmount(data).then(response=>{
          console.log('res',response)
            if(response.head.code == '00') {
              this.payUrl();
            }else{
              this.$alert(response.head.message, {
                confirmButtonText: '确定'
              })
              return
            }
            })
      }
    },
    async payUrl(){
      if(this.isPayType == '6'){
        this.$router.push({path:"/UMFPay",query:{id:this.orderObj.order_id,warehouseType:this.warehouseType}})
        return ;
      }
      if(this.isPayType == '7'){
        this.$router.push({path:"/UPOPPay",query:{id:this.orderObj.order_id,warehouseType:this.warehouseType}})
        return ;
      }
      const params = {
        order_id:this.orderId,
        pay_type:this.isPayType
      };
      this.loadingOpen();
      var response = await payOrder(params)
      this.loadingStop();
      if (response.head.code == '00') {
        var html = response.body.html.toString();
        if(this.isPayType === '4' || this.isPayType === '5' || this.isPayType === '22'){
          window.location.href = html
        }else if(this.isPayType == '3' || this.isPayType == '8' || this.isPayType == '10'){
          var message = ''
          if(this.isPayType == '3'){
            message = "银行转账后，请上传汇款凭证"
          }else if(this.isPayType == '8'){
            message = "下单后请到店进行支付取货"
          }else if(this.isPayType == '10'){
            message = "开具支票后，请拍照上传"
          }
          this.$alert(message, {
            confirmButtonText: '确定',
            callback: action => {
              this.$router.push({
                path:"/paySuccess",
                query:{
                  payType:parseInt(this.isPayType),
                  orderId:this.orderId,
                  warehouseType:this.warehouseType
                }
              });
            }
          });
          return ;
        }
      }
    },
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.pay::v-deep{
  padding: 30px 0;
  .border{
    border: 1px solid #ddd;
    padding: 25px;
    margin-bottom: 15px;
    background: #fff;
  }
  .pay_top{
    .p1{
      display: flex;
      align-items: center;
      font-size: 16px;
      color: #000;
      margin-bottom: 10px;
      i{
        width: 40px;
        height: 40px;
        display: inline-block;
        background: url(~@/assets/icons/icon_success.png);
        background-size: contain;
        background-repeat: no-repeat;
        background-position: center center;
        margin-right: 10px;
      }
    }
    .p2{
      font-size: 14px;
      color: #000;
      .span{
        color: $redColor;
        display: inline-block;
      }
    }
    .countDown2{

      span{
        color: $redColor;
      }
    }
    .bottom{
      border-top: 1px solid #f1f1f1;
      font-size: 14px;
      color: #999;
      margin-top: 20px;
      padding-top: 20px;
      display: flex;
      justify-content: space-between;
      .p3{
        line-height: 25px;
        span{
          color: $redColor;
        }
      }
      .right{
        cursor: pointer;
      }
    }
  }
  .pay_ul{
    .amount-p{
      display: flex;
      align-items: center;
    }
    .p1{
      color: #000;
      font-size: 14px;
      border-bottom: 1px solid #f1f1f1;
      margin-bottom: 30px;
      padding-bottom: 30px;
      margin-right: 30px;
      .span{
        color: $redColor;
        font-size: 22px;
      }
    }
    .pay_li{
      display: block;
      margin-bottom: 20px;
      width: 650px;
      img{
        height: 35px;
        margin-left: 10px;
      }
      .el-radio{
        display: flex;
        align-items: center;
      }
      .el-button{
        margin-left: 35px;
        padding: 15px 50px;
      }
       &.chargeAmountCss{
         display: flex;
         align-items: center;
       }
    }
    .pay_li:nth-last-child(1){
      margin-bottom: 0px;
    }
  }
}

.paylimit {
  display: flex;
  justify-content: flex-start;
  align-items: center;

  .limit-text {
    margin-left: 30px;
    font-size: 20px;
  }
}
</style>
