<template>
  <el-drawer
    title="领取优惠券"
    :visible.sync="couponDrawerData"
    :modalAppendToBody="false"
    :size="450"
    @close="close"
    direction="rtl">
    <ul class="coupon_ul">
      <li v-for="(obj,index) in couponListData" class="li" :key="obj.id">
        <template v-if="obj.type == 1">
          <div class="coupon_main">
            <div class="coupon_left">
              <h1 class="h1">
                <b>{{getCurrencyType()}}</b>{{obj.amount}}
              </h1>
              <p class="p1">部分特殊商品运费除外</p>
            </div>
            <div class="coupon_right">
              <div class="coupon_right_top">
                <p class="p2">
                  <span class="span">运费券</span>
                  运费优惠券
                </p>
              </div>
              <div class="coupon_right_bottom">
                <div class="time">
                  <el-button disabled v-if="obj.flag === 1">已领取</el-button>
                  <el-button type="danger" v-else @click="receiveCoupon(obj,index)">立即领取</el-button>

                </div>
                <div class="p3">
                  {{obj.start_time}} - {{obj.end_time}}
                </div>
              </div>
            </div>
          </div>
          <div class="coupon_detail">
            运费类：仅限抵扣运费使用。
          </div>
        </template>
        <template v-else-if="obj.type == 0 && obj.use_type == 0">
          <div class="coupon_main">
            <div class="coupon_left">
              <h1 class="h1">
                <b v-if="obj.discount_type == 0">{{getCurrencyType()}}</b>
                <b v-else>折</b>
                {{obj.amount}}
              </h1>
              <p class="p1" v-if="obj.discount_type == 0 || obj.discount_type == 2">满{{obj.min_point}}{{ getShopCurrencyName() }}可用</p>
              <p class="p1" v-else>满{{obj.min_point}}件可用</p>
            </div>
            <div class="coupon_right">
              <div class="coupon_right_top">
                <p class="p2">
                  <span class="span">通用券</span>
                  {{ obj.name ? obj.name : '现金抵用券' }}
                </p>
              </div>
              <div class="coupon_right_bottom">
                <div class="time">
                  <el-button disabled v-if="obj.flag === 1">已领取</el-button>
                  <el-button v-else type="danger" @click="receiveCoupon(obj,index)">立即领取</el-button>
                </div>
                <div class="p3">
                  {{obj.start_time}} - {{obj.end_time}}
                </div>
              </div>
            </div>
          </div>
          <div class="coupon_detail">
            通用类：所有商品皆可使用。
          </div>
        </template>
        <template v-else>
          <div class="coupon_main">
            <div class="coupon_left">
              <h1 class="h1">
                <b v-if="obj.discount_type == 0">{{getCurrencyType()}}</b>
                <b v-else>折</b>
                {{obj.amount}}
              </h1>
              <p class="p1" v-if="obj.discount_type == 0 || obj.discount_type == 2">满{{obj.min_point}}{{ getShopCurrencyName() }}可用</p>
              <p class="p1" v-else>满{{obj.min_point}}件可用</p>
            </div>
            <div class="coupon_right">
              <div class="coupon_right_top">
                <p class="p2">
                  <span class="span">限品券</span>
                  {{ obj.name ? obj.name : '现金抵用券' }}
                </p>
              </div>
              <div class="coupon_right_bottom">
                <div class="time">
                  <el-button disabled v-if="obj.flag === 1">已领取</el-button>
                  <el-button type="danger" v-else @click="receiveCoupon(obj,index)">立即领取</el-button>
                </div>
                <div class="p3">
                  {{obj.start_time}} - {{obj.end_time}}
                </div>
              </div>
            </div>
          </div>
          <div class="coupon_detail">
            限品类：仅限{{obj.limited_name}}使用。
          </div>
        </template>
      </li>
    </ul>
  </el-drawer>
</template>

<script>

import {getCurrency, getShopType} from "@/api/api"
import {getCouponList,receiveCoupon} from "@/api/shop/coupon"

import { mapState, mapActions, store } from "vuex";

export default {
  name: 'CouponList',
  props: [ 'couponList', 'couponDrawer'],
  components: {
  },
  
  computed: {
  },
  data() {
    return {
      couponListData:[],
      couponDrawerData:false
    }
  },
  watch:{
    couponDrawer(val){
      this.couponDrawerData = val
    },
    couponList(val){
      this.couponListData = val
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
    async init(){
      this.couponListData = this.couponList
    },
    getCurrencyType(){
      return getCurrency();
    },
    getShopCurrencyName() {
      if (getShopType() === "HK") {
        return "HKD";
      } else {
        return "元"
      }
    },
    async receiveCoupon(obj,index){
      this.loadingOpen();
      const params = {
        id:obj.id
      };
      var response = await receiveCoupon(params)
      this.loadingStop();
      if (response.head.code == '00') {
        if(response.head.code == "00"){
          this.$notify({
            title: '成功',
            message: '领取成功',
            type: 'success'
          });
          this.$emit('updateCouponList',index);

        }else{
        }
      }
    },
    close(val){
      this.$emit('updateCouponDrawer',false);
    }
  },
  
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.coupon_ul {
  padding: 15px;

  .li {
    background: #fff;
    margin-bottom: 10px;
    border: 1px solid #f0f0f0;

    .coupon_main {
      display: flex;
      justify-content: space-between;

      .coupon_left {
        position: relative;
        width: 150px;
        display: flex;
        flex-flow: column;
        text-align: center;
        justify-content: center;
        align-content: center;
        color: #fff;
        background: #f7575e;
      }

      .coupon_left:after {
        content: " ";
        position: absolute;
        width: 4px;
        height: 100%;
        background-size: 100% auto;
        background-image: url('~@/assets/icons/coupon_bg.png');
      }

      .coupon_right {
        flex: 1;
        min-height: 120px;
        display: flex;
        flex-flow: column;
        justify-content: space-between;

        .coupon_right_top {
          flex: 1;
          padding: 5px 5px 0;
        }
      }

      .h1 {
        font-size: 22px;
        font-weight: normal;

        b {
          font-size: 16px;
          margin: 0 2px;
        }
      }

      .p1 {
        font-size: 15px;
        margin: 0 auto;
        width: 80%;
      }

      .p2 {
        font-size: 16px;
        color: #333;
        padding-bottom: 10px;

        .span {
          background: #f7575e;
          color: #fff;
          font-size: 12px;
          line-height: 12px;
          border-radius: 15px;
          padding: 4px 10px;
          display: inline-block;
        }
      }

      .time {
        display: flex;
        justify-content: flex-end;
        align-items: center;
        color: #999;
        font-size: 13px;
        padding: 0 5px;

        .el-button {
          border-radius: 5px;
          padding: 7px 10px;
          font-size: 12px;
        }
      }

      .p3 {
        display: flex;
        justify-content: space-between;
        align-items: center;
        color: #999;
        font-size: 13px;
        border-top: 1px solid #f0f0f0;
        border-bottom: 1px solid #f0f0f0;
        margin-top: 5px;
        padding: 5px;

        .i {
          background: #ddd;
          color: #fff;
          font-size: 12px;
          border-radius: 50%;
          display: flex;
          justify-content: center;
          align-items: center;
          padding: 2px;
        }
      }
    }

    .coupon_detail {
      padding: 5px 10px;
      color: #999;
      font-size: 14px;
    }
  }


}

</style>
