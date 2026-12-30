<template>
  <div >
    <van-nav-bar title="优惠券" left-text="" left-arrow @click-left="back">
    </van-nav-bar>
    <van-tabs v-model="active">
      <van-tab :title="notUseTotal === null ? '未使用' : '未使用（' + notUseTotal + '）'">
        <div class="order_content">
          <CouponList :h5CouponStatus="0"/>
        </div>
      </van-tab>
      <van-tab :title="usedTotal === null ? '已使用' : '已使用（' + usedTotal + '）'">
        <div class="order_content">
          <CouponList :h5CouponStatus="1"/>
        </div>
      </van-tab>
      <van-tab :title="overdueTotal === null ? '已过期' : '已过期（' + overdueTotal + '）'">
        <div class="order_content">
          <CouponList :h5CouponStatus="2"/>
        </div>
      </van-tab>
      <van-tab :title="stoppedTotal === null ? '已停用' : '已停用（' + stoppedTotal + '）'">
        <div class="order_content">
          <CouponList :h5CouponStatus="-1"/>
        </div>
      </van-tab>
    </van-tabs>
  </div>
</template>

<script>
import CouponList from "@/layouts/couponList"
import {getCouponCount} from "@/api/shop/coupon"
import {getCurrency} from "@/api/api"


export default {
    name: 'coupon',
    mixins: [],
    components: {
      CouponList
    },
    props: {},
    data() {
      return {
        active:0,

        notUseTotal: null,
        usedTotal: null,
        overdueTotal: null,
        stoppedTotal: null,
      }
    },
    computed: {},

    watch: {},

    created() {
      this.initCouponCount();
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      initCouponCount() {
        const notUse = this.initCouponCountParams(0);
        getCouponCount(notUse).then(response => {
          this.notUseTotal = response.data.body.total;
        });

        const used = this.initCouponCountParams(1);
        getCouponCount(used).then(response => {
          this.usedTotal = response.data.body.total;
        });

        const overdue = this.initCouponCountParams(2);
        getCouponCount(overdue).then(response => {
          this.overdueTotal = response.data.body.total;
        });

        const stopped = this.initCouponCountParams(-1);
        getCouponCount(stopped).then(response => {
          this.stoppedTotal = response.data.body.total;
        });

      },
      initCouponCountParams(status) {
        return {
          'h5_coupon_status': status
        };
      },
      back() {
        this.$router.back()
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
  .order_content{
    height: calc(100vh - 90px);
    overflow: auto;
  }
  /deep/  .van-tabs__wrap{
    border-bottom: 1px solid #ddd;
  }
</style>

