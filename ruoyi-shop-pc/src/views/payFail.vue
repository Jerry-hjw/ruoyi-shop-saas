<template>
  <div class="layout pay">
    <div class="pay_div">
      <div class="payHeader">
        <i class="el-icon-error icon"></i>
        <div class="">
          <p class="p1">很抱歉,支付失败</p>
          <p class="p2">请重新支付</p>
          <el-button type="primary" @click="go('/user/order')">查看订单列表</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>

export default {
  name: 'payFail',
  props: [],
  components: {
  },
  computed: {
  },
  data() {
    return {
    }
  },
  async mounted() {
  },
  methods: {
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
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
    .icon{
      font-size: 70px;
      color: #f7575e;
      margin-right: 30px;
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
