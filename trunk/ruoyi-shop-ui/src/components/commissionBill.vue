<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="查看账单"
      left-text="" left-arrow @click-left="back"
    />
    <van-cell title="选择日期区间" icon="notes-o" :value="date" @click="show = true"/>
    <div class="commissionBill">
      <van-collapse v-model="activeNames">
        <template v-for="order in orderList">
        <van-collapse-item  :name="order.order_sn">
          <template #title>
            <div class="title">
              <h1 class="h1">交易分润</h1>
              <p class="p1">{{ order.create_time }}</p>
            </div>
          </template>
          <template #value>
            <div class="value">
              {{ order.actual_refund ? '+' + order.actual_refund : '' }}
            </div>
          </template>
          <template #default>
            <div class="default">
              <div class="p">
                <span class="span">
                  订单状态
                </span>
                <span class="span1">
                  {{ formatOrderStatus(order.status) }}
                </span>
              </div>
              <div class="p">
                <span class="span">
                  订单编号
                </span>
                <span class="span1">
                  {{ order.order_sn }}
                </span>
              </div>
              <div class="p">
                <span class="span">
                  下单时间
                </span>
                <span class="span1">
                  {{ order.create_time }}
                </span>
              </div>
              <div class="p">
                <span class="span">
                  预计佣金
                </span>
                <span class="span1">
                  {{ order.distributor_profit ? (getCurrencyType() + ' ' + order.distributor_profit) : '暂无' }}
                </span>
              </div>
              <div class="p">
                <span class="span">
                  实付佣金
                </span>
                <span class="span1">
                  {{ order.actual_refund ? '+' + (getCurrencyType() + ' ' + order.actual_refund) : '暂无' }}
                </span>
              </div>
              <div class="p">
                <span class="span">
                  是否退款
                </span>
                <span class="span1">
                  {{ order.return_status === 1 ? "是" : "否" }}
                </span>
              </div>
              <div class="p">
                <span class="span">
                  结算状态
                </span>
                <span class="span1">
                  {{ formatSettlementStatus(order.settlement_status) }}
                </span>
              </div>
            </div>
          </template>
        </van-collapse-item>
        </template>
      </van-collapse>

    </div>
    <van-calendar v-model="show"
      type="range"
      @confirm="onConfirm"
      allow-same-day
      :default-date="defaultDateRange"
      :min-date="minDate"
      :max-date="maxDate"/>
  </div>
</template>

<script>
import {getCommissionOrderList} from "@/api/shop/commission";
import {OrderStatusEnum} from "@/enums/orderEnum"
import {SettlementStatusEnum} from "@/enums/settlementStatusEnum";
import {getCurrency} from "@/api/api";

export default {
  name: 'commissionBill',
  mixins: [],
  components: {},
  props: {},
  data() {
    return {
      date: '',
      defaultDateRange: [],
      minDate: new Date(2000, 0, 1),
      maxDate: new Date(2100, 0, 1),
      show: false,
      start: null,
      end: null,
      loading: false,
      activeNames: [],
      orderList:[],
      form:{
        begin_time:null,
        end_time:null
      }
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initDate();
    this.getList();
  },

  mounted() {
  },

  destroyed() {
  },

  filters: {
  },

  methods: {
    initDate() {
      const lastDay = new Date();
      const firstDay = new Date(lastDay);
      firstDay.setDate(lastDay.getDate() - 30);
      let dateArray = [];
      dateArray[0] = firstDay;
      dateArray[1] = lastDay;

      this.defaultDateRange = dateArray;
      this.setShowDate(dateArray);
      this.form.begin_time = `${this.formatDate(firstDay)}`;
      this.form.end_time = `${this.formatDate(lastDay)}`;
    },
    back() {
      this.$router.back()
    },
    formatDate(date) {
      return `${date.getFullYear()}-${date.getMonth() + 1}-${date.getDate()}`;
    },
    getList(){
      getCommissionOrderList(this.form).then(response => {
        this.orderList = response.data.body.commission_order_detail_model_list;
        console.log(this.orderList)
      })
    },
    setShowDate(date) {
      const [start, end] = date;
      this.date = `${this.formatDate(start)} ~ ${this.formatDate(end)}`;
    },
    onConfirm(date) {
      console.log(date)
      const [start, end] = date;
      this.show = false;
      this.start = `${this.formatDate(start)}`;
      this.end = `${this.formatDate(end)}`;
      this.setShowDate(date);
      console.log("asdadad",this.start)
      this.form.begin_time = this.start;
      this.form.end_time = this.end;
      this.getList(this.form)
      // this.refreshCommissionListList();
    },
    formatOrderStatus(value) {
      for(var i=0;i<OrderStatusEnum.length;i++){
        if(value == OrderStatusEnum[i].code){
          return OrderStatusEnum[i].name
        }
      }
    },
    formatSettlementStatus(value) {
      for(var i=0;i<SettlementStatusEnum.length;i++){
        if(value == SettlementStatusEnum[i].code){
          return SettlementStatusEnum[i].name
        }
      }
    },
    getCurrencyType(){
      return getCurrency();
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
.van-cell{
  /deep/ .van-icon-notes-o{
    font-size: 22px;
    color: #f7575e;
  }
}
.commissionBill{
  margin: 15px;
  .van-collapse-item {
    border-radius: 10px;
    margin-bottom: 15px;
    overflow: hidden;
  }
  /deep/ .van-cell--clickable:active{
    background: #fff;

  }
  /deep/ .van-cell--clickable{
     box-shadow: 0px 0px 15px 0px #eee;
  }
  /deep/ .van-cell{
    align-items: center;
  }
  /deep/ .van-collapse-item__content{

  }
  .title{
    .h1{
      font-size: 15px;
      color:#000
    }
    .p1{
      font-size: 14px;
      color: #999;
    }
  }
  .value{
    font-size: 16px;
    color:#333
  }
  .default{
    .p{
      color:#999;
      font-size: 14px;
      display: flex;
      justify-content: space-between;
      margin-bottom: 5px;
      .span1{
        color: #333;
      }
      .red{
        color:#f7575e ;
      }
      .green{
        color: #4e9622;
      }
    }
  }
}
</style>

