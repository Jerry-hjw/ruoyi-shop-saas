<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu/>
      </div>
      <div class="user_main commissionDetail">
        <h1 class="h1">
          佣金详情
          <el-button type="primary" size="small" @click="back()">返回</el-button>
        </h1>
        <div class="commissionDetail_main">
          <template v-if="isWithdraw=='true'">
            <p class="p1">提现单状态：{{orderDetail.withdraw_status | withdrawStatusFormat}}</p>
            <p class="p1">提现单编号：{{orderDetail.withdraw_serial_number}}</p>
            <p class="p1 mb20">提现时间：{{orderDetail.withdraw_time}}</p>
            <p class="p1">提现金额：{{getCurrency()}}{{orderDetail.withdraw_amount}}</p>
            <p class="p1 mb20">到账金额：{{getCurrency()}}{{orderDetail.arrival_amount}}</p>
            <p class="p1">收款银行卡：{{orderDetail.bank_card_number}}</p>
          </template>
          <template v-else>
            <p class="p1">
              订单状态：
              <template>{{ orderDetail.status | statusFormat}}</template>
              <!-- statusFormat -->
            </p>
            <p class="p1">订单编号：{{orderDetail.order_sn}}</p>
            <p class="p1">下单时间：{{orderDetail.order_time}}</p>
            <p class="p1 mb20">返利时间：{{orderDetail.commission_time}}</p>

            <p class="p1">订单金额：{{getCurrency()}} {{orderDetail.pay_amount}}</p>
            <template v-if="orderDetail.refund_amount">
              <p class="p1">订单商品金额：{{getCurrency()}} {{orderDetail.total_amount}}</p>
              <p class="p1">退款商品金额：-{{getCurrency()}} {{orderDetail.refund_amount}}</p>
            </template>
            <p class="p1 mb20">获得佣金：<span class="span1">+ {{getCurrency()}} {{orderDetail.commission_amount}}</span></p>


            <template v-if="orderDetail.warehouse_type === 0 || orderDetail.warehouse_type === 1">
              <p class="p1">收件人：{{orderDetail.receiver_name}}</p>
              <p class="p1">收件人手机号：{{orderDetail.receiver_phone}}</p>
            </template>
          </template>
        </div>

      </div>
    </div>
  </div>
</template>

<script>
import {getCommissionDetail} from "@/api/shop/commission"

import UserMenu from "@/components/userMenu";
import {WithdrawRecordStatus} from "@/enums/commissionEnum"
import {OrderStatusEnum} from "@/enums/orderEnum"
import {getCurrency, getShopType} from "@/api/api"
import { mapState, mapActions, store } from "vuex";

export default {
  name: 'UserCommissionDetail',
  props: [],
  components: {
    UserMenu
  },
  computed: {
  },
  filters: {
    statusFormat(code) {
      for (const o of OrderStatusEnum) {
        if (code === o.code) {
          return o.name;
        }
      }
    },
    withdrawStatusFormat(code) {
      for (const o of WithdrawRecordStatus) {
        if (o.code === code) {
          return o.name;
        }
      }
    }
  },
  data() {
    return {
      id:null,
      isWithdraw:null,
      type:null,
      orderDetail:{}
    }
  },
  async mounted() {
    this.id = this.$route.query.id;
    this.isWithdraw = this.$route.query.isWithdraw
    this.type = this.$route.query.type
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
    async init(){
      await this.getCommissionDetail()
    },
    async getCommissionDetail(){
      this.loadingOpen();
      const params = {
        id: this.id,
        is_withdraw: this.isWithdraw,
        type:this.type
      };
      var response = await getCommissionDetail(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.orderDetail = response.body;
      }
    }
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }
}
.commissionDetail::v-deep{

  .commissionDetail_main{
    padding:30px 20px;
    .p1{
      font-size: 16px;
      color: #000;
      line-height: 30px;
      .span1{
        color: #449745;
      }
    }
    .mb20{
      margin-bottom: 20px;
    }
  }
}
</style>
