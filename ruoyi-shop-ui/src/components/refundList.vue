<template>
  <div>
    <van-nav-bar title="退款清单" left-text="" left-arrow @click-left="go('/personal')"/>
    <van-tabs v-model="active">
      <van-tab title="全部">
        <order-refund-list :show-refund-status="-1"/>
      </van-tab>
      <van-tab title="待审批">
        <order-refund-list :show-refund-status="0"/>
      </van-tab>
      <van-tab title="待入库">
        <order-refund-list :show-refund-status="1"/>
      </van-tab>
      <van-tab title="待退款">
        <order-refund-list :show-refund-status="2"/>
      </van-tab>
      <van-tab title="已完成">
        <order-refund-list :show-refund-status="3"/>
      </van-tab>
    </van-tabs>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api"
import OrderRefundList from "@/layouts/orderRefundList"

export default {
  name: 'refundList',
  mixins: [],
  components: {
    OrderRefundList
  },
  props: {},
  data() {
    return {
      active: 0,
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
    back() {
      this.$router.go(-1)
    },
    go(page) {
      this.$router.push(page);
    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.order_content {
  height: calc(100vh - 90px);
  overflow: auto;
}

/deep/ .van-tabs__wrap {
  border-bottom: 1px solid #ddd;
}
</style>

