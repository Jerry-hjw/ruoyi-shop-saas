<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="佣金详情"
      left-text="" left-arrow @click-left="back"
    />
    <div class="bg-extend"></div>
    <div class="order-container">
      <div class="address-container">
        <div v-show=" this.$route.query.approve_time!='' ">
          <div class="goods-list">

            <div class="">{{ '调整编号：' + this.$route.query.original_no }}</div>
            <div class="">{{ '调整时间：' + this.$route.query.approve_time }}</div>
            <div class="" v-if="this.$route.query.deposited_amount !='' ">{{ '调整佣金：'   +' '+ getCurrencyType()+' +' + this.$route.query.deposited_amount }}</div>
            <div class="" v-if="this.$route.query.withdraw_amount!=''">{{ '调整佣金：' +'  '  + getCurrencyType() + ' ' + this.$route.query.withdraw_amount }}</div>
            <div class="">{{ '备注：' +   this.$route.query.remark }}</div>

          </div>
        </div>


        <div v-show=" this.$route.query.approve_time=='' &&  this.$route.query.isWithdraw === 'true'">
          <div class="goods-list">
            <div class="">提现单状态：<span class=""><template>{{
                orderDetail.withdraw_status | withdrawStatusFormat
              }}</template></span></div>
            <div class="">{{ '提现单编号：' + orderDetail.withdraw_serial_number }}</div>
            <div class="">{{ '提现时间：' + orderDetail.withdraw_time }}</div>
            <div class="br"/>
            <div class="">{{ '提现金额：' + getCurrencyType()  + orderDetail.withdraw_amount }}</div>
<!--            <div class="">{{ '提现手续费:' + getCurrencyType() + orderDetail.withdraw_charge }}</div>-->
            <div class="">{{ '到账金额：' + getCurrencyType() +  orderDetail.arrival_amount }}</div>
            <div class="br"/>
            <div class="">{{ '收款银行卡：' + orderDetail.bank_card_number }}</div>
          </div>
        </div>
        <div v-show=" this.$route.query.approve_time=='' && this.$route.query.isWithdraw === 'false'">
          <div class="goods-list" v-if="this.$route.query.type === 'distribute'">
            <div class="">订单状态：<span class=""><template>{{ orderDetail.status | statusFormat }}</template></span></div>
            <div class="">{{ '订单编号：' + orderDetail.order_sn }}</div>
            <div class="">{{ '下单时间：' + orderDetail.order_time }}</div>
            <div class="">{{ '返利时间：' + orderDetail.commission_time }}</div>
            <div class="br"/>
            <div class="">{{ '订单金额：'+ getCurrencyType() + ' ' + orderDetail.pay_amount }}</div>
            <div class="" v-if="orderDetail.refund_amount">
              <div>
                <div class="">{{ '订单商品金额：' + getCurrencyType() + ' ' + orderDetail.total_amount }}</div>
              </div>
              <div>
                <div class="">{{ '退款商品金额：-' + getCurrencyType() + ' ' + orderDetail.refund_amount }}</div>
              </div>
            </div>
            <div class="">获得佣金：<span class="amount-red">{{ '+' + getCurrencyType() + ' ' +  orderDetail.commission_amount }}</span></div>
            <div v-if="orderDetail.receiver_name != null">
              <div class="">{{ '收件人：' + orderDetail.receiver_name }}</div>
              <div class="">{{ '收件人手机号：' + orderDetail.receiver_phone }}</div>
            </div>
          </div>
          <div class="goods-list" v-if="this.$route.query.type === 'alliance'">
            <div class="">{{ '结算单编号：' + orderDetail.settle_sn }}</div>
            <div class="">{{ '结算时间：' + orderDetail.settle_time }}</div>
            <div class="br"/>
            <div class="">{{ '总金额：' + getCurrencyType() + ' ' + orderDetail.settle_amount_total }}</div>
            <div class="">{{ '基本分润金额：' + getCurrencyType() + ' ' + orderDetail.base_amount }}</div>
            <div class="">{{ '基本分润比例：' + orderDetail.base_profit_percent + '%' }}</div>
            <div class="">{{ '超额分润金额：' + getCurrencyType() + ' ' + orderDetail.super_amount }}</div>
            <div class="">{{ '超额分润比例：' + orderDetail.super_profit_percent + '%' }}</div>
            <div class="">
              结算金额：<span class="amount-red">{{ getCurrencyType() + ' ' + orderDetail.settle_amount }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {WithdrawRecordStatus} from "@/enums/commissionEnum"
import {OrderStatusEnum} from "@/enums/orderEnum"
import {getCommissionDetail} from "@/api/shop/commission.js"
import chat from "@/assets/icon/chat.png"
import {toFixed} from "@/utils/common";
import {getCurrency} from "@/api/api"

export default {

  name: 'orderDetail',

  mixins: [],

  components: {},

  props: {},

  data() {
    return {
      currency: null,
      chat: chat,
      checked: true,
      value: 1,
      checked2: false,
      value2: 1,
      orderDetail: {},
      isWithdraw: this.$route.query.isWithdraw,
      type: this.$route.query.type
    }
  },

  computed: {},

  watch: {},

  created() {
    this.currency = getCurrency();
    const id = this.$route.query.id;
    if (this.isWithdraw !== null && id !== null) {
      const params = {
        'id': id,
        'is_withdraw': this.isWithdraw,
        'type': this.type
      }
      getCommissionDetail(params).then(response => {
        this.orderDetail = response.data.body;
      })
    }
  },

  mounted() {
  },

  destroyed() {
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

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back() {
      this.$router.back()
    },
    toFixed(value) {
      return toFixed(value)
    }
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
  margin: -50px 15px 10px;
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

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>

