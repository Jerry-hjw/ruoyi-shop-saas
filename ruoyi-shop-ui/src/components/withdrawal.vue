<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="提现"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">
      <div class="dataRegistrationList">
        <div class="paddingB20">
          <span class="withdrawal_font2">请选择到账银行</span>
        </div>

        <div>
          <van-cell center :title="withdrawalData.bank_name" :label="withdrawalData.account_no" is-link :to="{name : 'choiceBank'}"/>
        </div>
      </div>
      <div class="dataRegistrationList" v-if="withdrawalData.id">
        <div class="paddingB20">
          <span class="withdrawal_font2">提取金额</span>
        </div>

        <div
          class="flexContainer flexBetween withdrawal-container"
        >
          <span class="withdrawal_font3 marginR10">{{getCurrencyType()}}</span>
          <input
            type="number"
            min="0"
            class="flexAuto withdrawal_font3 withdrawal_inp"
            placeholder="输入提取金额"
            v-model="withdrawalData.withdrawal_amount"
            :disabled="withdrawalData.withdrawal_total_amount < 0"
            @keyup="withdrawalTotal"
          >
        </div>
        <div class="solid"></div>
        <div class="flexContainer flexBetween marginT10 all-withdrawal">
          <span class="withdrawal_font4">可提现金额 <span class="font-bold">{{withdrawalData.withdrawal_total_amount}}</span> {{ getShopCurrencyName() }}</span>
          <span class="withdrawal_font1" @click="withdrawalAll">全部提现</span>
        </div>
        <div class="features flexContainer flexBetween">
          <div style="line-height:24px;color:#333;opacity: 0.5;">
            <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
            提现会在5个工作日内到账。
          </div>
        </div>
      </div>

      <div class="verified-btn">
        <van-button
          type="danger"
          block
          @click="submitWithdrawalData"
          :disabled="!withdrawalData.id"
        >提现</van-button>
      </div>

    </div>
  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api";
import { } from "@/api/api.js"
import { getWithdrawalData,saveWithdrawalData } from "@/api/shop/withdrawal.js"
import {Notify} from "vant";
import chat from "@/assets/icon/chat.png"
import {toFixed} from "@/utils/common";

export default {

  name: 'withdrawal',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      chat: chat,
      checked: true,
      value: 1,
      checked2: false,
      value2: 1,
      withdrawalData:{ id: null,bank_name: null,account_no: null,withdrawal_amount: null,withdrawal_total_amount: null},
      withdrawal_total_amount: 0
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initData();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    initData(){
      let wid = this.$route.query.id;
      if(wid && wid != null){
        this.withdrawalData.id = parseInt(wid);
      }
      console.log("this.withdrawalData.id",this.withdrawalData.id)
      getWithdrawalData({id:this.withdrawalData.id}).then(response => {
        this.withdrawalData.id = response.data.body.id;
        this.withdrawalData.bank_name = response.data.body.bank_name;
        this.withdrawalData.account_no = response.data.body.account_no;
        this.withdrawalData.withdrawal_total_amount = response.data.body.withdrawal_total_amount;
        this.withdrawal_total_amount = response.data.body.withdrawal_total_amount;
      })
    },
    back() {
      this.$router.push({path:'/commission'})
    },
    withdrawalAll(){
      this.withdrawalData.withdrawal_amount = this.withdrawalData.withdrawal_total_amount;
      this.withdrawalData.withdrawal_total_amount = 0;
    },

    withdrawalTotal(){
      if (this.withdrawalData.withdrawal_amount < 0 ){
        Notify({type: 'warning', message: '提取金额不能小于0'});
        this.withdrawalData.withdrawal_amount = 0
        this.withdrawalData.withdrawal_total_amount = this.withdrawal_total_amount;
        return ;
      }
      if (this.withdrawal_total_amount < this.withdrawalData.withdrawal_amount){
        Notify({type: 'warning', message: '提取金额超过可提取金额'});
        this.withdrawalData.withdrawal_amount = this.withdrawal_total_amount
        this.withdrawalData.withdrawal_total_amount = 0;
        return ;
      }
      if (this.withdrawal_total_amount == 0){
        Notify({type: 'warning', message: '可提现余额为0,不能提现'});
        this.withdrawalData.withdrawal_amount = 0
        return;
      }
      if (this.withdrawalData.withdrawal_amount.toString().split(".")[1]){
        if (this.withdrawalData.withdrawal_amount.toString().split(".")[1].length > 2){
          Notify({type: 'warning', message: '提现余额不能超过两位小数,请重新输入'});
          return;
        }
      }

      this.withdrawalData.withdrawal_total_amount = this.toFixed(parseFloat(this.withdrawal_total_amount - this.withdrawalData.withdrawal_amount))
    },
    submitWithdrawalData(){
      if (this.withdrawalData.withdrawal_amount == null || this.withdrawalData.withdrawal_amount == undefined  || this.withdrawalData.withdrawal_amount.toString().trim() == ''){
        Notify({type: 'warning', message: '提取金额不能为空'});
        return;
      }
      if (this.withdrawal_total_amount < this.withdrawalData.withdrawal_amount){
        Notify({type: 'warning', message: '提取金额超过可提取金额'});
        this.withdrawalData.withdrawal_amount = this.withdrawal_total_amount
        this.withdrawalData.withdrawal_total_amount = 0;
        return ;
      }
      if (this.withdrawal_total_amount == 0){
        Notify({type: 'warning', message: '可提现余额为0,不能提现'});
        this.withdrawalData.withdrawal_amount = 0
        return;
      }
      if (this.withdrawalData.withdrawal_amount < 0){
        Notify({type: 'warning', message: '提现余额小于0,不能提现'});
        return;
      }
      if (this.withdrawalData.withdrawal_amount == 0){
        Notify({type: 'warning', message: '提现余额等于0,不能提现'});
        return;
      }
      if (this.withdrawalData.withdrawal_amount.toString().split(".")[1]){
        if (this.withdrawalData.withdrawal_amount.toString().split(".")[1].length > 2){
          Notify({type: 'warning', message: '提现余额不能超过两位小数,请重新输入'});
          return;
        }
      }
      saveWithdrawalData(this.withdrawalData).then(response => {
        console.log('response', response)
        if (response.data.body.success) {
          Notify({type: 'success', message: '提现成功，请等待审核'});
          this.initData();
          this.withdrawalData.withdrawal_amount = '';
        } else {
          if (response.data.head.message) {
            Notify({type: 'warning', message: response.data.head.message});
          } else {
            Notify({type: 'warning', message: '提现失败'});
          }
          this.initData();
        }
      })
    },
    toFixed(value){
      return toFixed(value)
    },
    getShopCurrencyName() {
      if (getPlatFormType() !== "CN") {
        return getCurrency();
      } else {
        return "元"
      }
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
/deep/ .van-hairline--bottom::after {
  border-bottom-width: 0;
}
.header {
  background: @primary-color;
}
.cart-header-right {
  color: #fff;
}
.cart-body {
  padding: 0 15px 0;
}
.bg-extend {
  background: @primary-color;
  width: 100%;
  height: 70px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 0px;
  padding: 10px 15px;
  background: #fff;
  width: 100%;
  border-top-left-radius: 10px;
  border-top-right-radius: 10px;
  box-shadow: 0 0 5px #ccc;
}
.cart-btn {
  width: 100%;
  height: 36px;
  line-height: 36px;
  color: #fff;
  text-align: center;
  background: #e62129;
  border-radius: 5px;
}
.cart-total {
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-start;
  font-size: 12px;
  margin-right: 10px;
  span {
    color: #e62129;
    font-size: 16px;
    margin-right: 10px;
  }
}
.sub-warehouse {
  margin: 0 10px 10px;
}
.order-container {
  margin: 15px 0px 10px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
}
.address-container-list {
  padding: 0px 0 10px 10px;
  border-bottom: 1px solid #f4f4f4;
}
.address-container-list:last-child {
  padding-bottom: 0px;
  border-bottom: none;
}
.address-title {
  font-weight: 600;
  font-size: 15px;
  margin-bottom: 5px;
}
.address-left {
  img {
    width: 20px;
    margin-right: 5px;
  }
}
.address-right {
  img {
    width: 8px;
    margin-left: 10px;
  }
}
.address-center {
  line-height: 25px;
}
.init-address {
  padding: 2px 10px;
  color: #fff;
  background: #fe6f61;
  border-radius: 10px;
  font-size: 12px;
}

.cart-list-left {
  img {
    width: 75px;
    height: 75px;
    margin-right: 10px;
    object-fit: contain;
  }
}
.cart-list {
  border-bottom: 1px solid #f4f4f4;
  padding-bottom: 10px;
}
.cart-list:last-child {
  padding-top: 10px;
  border-bottom: none;
}
.cart-list-right-title {
  font-weight: 500;
  line-height: 20px;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 5px;
}
.cart-list-right-top-right {
  margin-left: 10px;
  text-align: right;
}
.cart-list-right-total {
  color: #999;
}
.coupon-left {
}
.coupon-right {
  justify-content: flex-end;
  color: #999;
}
.goods-list {
  margin-bottom: 5px;
  color: #333;
  .address-right {
    color: #333;
  }
}
.amount-red {
  color: #e62129 !important;
}
.order-detail-top {
  border-bottom: 1px solid #f4f4f4;
  margin-bottom: 10px;
  padding-bottom: 10px;
}
.order-detail-top-name {
  margin-bottom: 5px;
  span {
    margin-right: 10px;
  }
}
.order-detail-top-address {
  color: #999;
}
.br {
  margin-bottom: 20px;
}
.dataRegistrationList{
  background: #fff;
  margin-bottom: 15px;
}
.paddingB20{
  padding: 16px 16px 5px;
  font-size: 16px;
  font-weight: 500;
}
.withdrawal_font3 {
    font-size: 18px;
    line-height: 26px;
}
.marginR10 {
    margin-right: 10px;
}
.solid {
    border-top: 1px solid #f5f5f5;
    margin: 0 16px;
}
.marginT10 {
    margin-top: 10px;
}
.withdrawal_font4 {
    line-height: 28px;
    font-size: 14px;
    color: #333333;
}
.withdrawal_font1 {
    font-size: 14px;
    font-weight: 600;
    color: #e62129;
}
.withdrawal-container{
  padding: 10px 16px;
  input{
    border: none;
  }
}
.all-withdrawal{
  padding: 0 16px 10px 16px;
}
.verified-btn{
  padding: 0 16px;
}
input::-webkit-outer-spin-button,
input::-webkit-inner-spin-button {
  -webkit-appearance: none;
        }
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>

