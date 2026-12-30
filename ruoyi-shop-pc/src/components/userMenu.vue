<template>
  <div class="user_menu">
    <h1 class="h1">
      个人中心
    </h1>
    <ul class="user_ul">
      <li :class="['UserOrder'].includes(pageName)?'active':''" @click="go('/user/order')">我的订单</li>
      <li :class="['UserCoupon'].includes(pageName)?'active':''" @click="go('/user/coupon')">我的优惠券</li>
    </ul>
    <ul class="user_ul">
      <li :class="['UserPersonalInformation'].includes(pageName)?'active':''" @click="go('/user/personalInformation')">帐号管理</li>
      <li :class="['UserIntegral'].includes(pageName)?'active':''" @click="go('/user/integral')">我的积分</li>
      <li :class="['UserVrified'].includes(pageName)?'active':''" @click="go('/user/verified')">实名认证</li>
      <li :class="['UserAddress'].includes(pageName)?'active':''" @click="go('/user/address')">收货地址</li>
      <li :class="['UserRefundList'].includes(pageName)?'active':''" @click="go('/user/refundList')">退货清单</li>
    </ul>
    <!-- <ul class="user_ul">
      <li :class="['Index'].includes(pageName)?'active':''" @click="go('#')">消息中心</li>
    </ul> -->
    <ul class="user_ul">
      <template v-if="memberProfile.distributor_id!= -1">
        <li v-if="memberProfile.distributor_id == null" :class="['UserDistributor'].includes(pageName)?'active':''" @click="go('/user/distributor')">成为分销商</li>
        <li v-if="memberProfile.distributor_id != null" :class="['UserCommission','UserCommissionDetail', 'UserApplyWait', 'UserDisable', 'UserWithdrawal'].includes(pageName)?'active':''" @click="goPage(memberProfile.audit_status,memberProfile.status)">佣金管理</li>
      </template>
      <li :class="['UserBankLists'].includes(pageName)?'active':''" @click="go('/user/bankLists')">银行卡管理</li>
    </ul>
    <ul class="user_ul">
      <li :class="['UserCollection'].includes(pageName)?'active':''" @click="go('/user/collection')">我收藏的商品</li>
    </ul>
    <ul class="user_ul">
      <li :class="['UpdateTakeDeliveryPassword'].includes(pageName)?'active':''" @click="go('/user/updateTakeDeliveryPassword')">修改提货密码</li>
      <li :class="['UserChangePassword'].includes(pageName)?'active':''" @click="go('/user/changePassword')">修改密码</li>
    </ul>
  </div>
</template>

<script>
import { getMemberProfile } from '@/api/shop/personal'
export default {
  name: 'UserMenu',
  components: {
  },
  props: [],
  data() {
    return {
      pageName: null,
      memberProfile: {
        distributor_id:-1
      }
    }
  },
  computed: {
  },
  watch: {
    $route(to, from) {
      // this.pageName = to.name
    }
  },
  async mounted() {
    this.pageName = this.$route.name
    await this.initMemberProfile()
  },
  methods: {
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    goPage(auditStatus, status) {
      if (auditStatus === 0) {
        this.$router.push('/user/applyWait')
        return
      }
      if (status === '0') {
        this.$router.push('/user/disable')
        return
      }
      this.$router.push('/user/commission')
    },
    async initMemberProfile() {
      const response = await getMemberProfile()
      this.memberProfile = response.body
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user_menu{
  .h1{
    font-size: 18px;
    color: #000;
    margin: 0 0 20px;
    border-bottom: 1px solid #ddd;
    height: 40px;
  }
  .user_ul{
    border-bottom: 1px solid #ddd;
    color: #000;
    margin-bottom: 15px;
    li{
      font-size: 16px;
      margin-bottom: 15px;
      border-left: 5px solid #fff;
      padding-left: 10px;
      cursor:pointer;
    }
    li:hover,
    li.active{
      border-left: 5px solid $redColor;
      color: $redColor;
      font-weight: bold;
    }
  }
  .user_ul:nth-last-child(1){
    border-bottom: 0px;
  }
}
</style>
