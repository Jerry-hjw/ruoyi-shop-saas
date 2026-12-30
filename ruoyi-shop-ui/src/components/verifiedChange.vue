<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="实名认证"
      left-text="" left-arrow @click-left="back"
    >
      <template #right>
        <div class="cart-header-right" @click="add">新增实名</div>
      </template>
    </van-nav-bar>
    <div class="order-container">

      <div class="address-container flexContainer flexCenter" @click="change('1')">
        <div class="order-detail-top flexAuto">
          <div class="order-detail-top-name"><span>陈达尔文</span></div>
          <div class="order-detail-top-address">4404211*****1564</div>
        </div>
        <div class="flexContainer flexCenter">

            <van-radio-group v-model="radio">
              <van-radio name="1"></van-radio>
            </van-radio-group>

        </div>
      </div>

      <div class="address-container flexContainer flexCenter" @click="change('2')">
        <div class="order-detail-top flexAuto">
          <div class="order-detail-top-name"><span>陈达尔文</span></div>
          <div class="order-detail-top-address">4404211*****1564</div>
        </div>
        <div class="flexContainer flexCenter">

            <van-radio-group v-model="radio">
              <van-radio name="2"></van-radio>
            </van-radio-group>

        </div>
      </div>

      <div class="verified-btn">
        <van-button
          type="danger"
          block
        >确认选择</van-button>
      </div>

    </div>

  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import { } from "@/api/api.js"
import chat from "@/assets/icon/chat.png"

export default {

  name: 'verifiedChange',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      radio: '1'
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
      this.$router.back()
    },
    add() {
      this.$router.push('/verifiedEdit')
    },
    change(index) {
      this.radio = index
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
  margin: 15px 15px 10px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
  min-height: 80px;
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
  margin-right: 10px;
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
.address-handle{
  font-size: 12px;
  img{
    width: 17px;
    margin-right: 5px;
  }
}
.address-handle-btn{
  margin-right: 15px;
}
.order-detail-bottom{
  font-size: 12px;
}
.cart-header-right {
  color: #fff;
}
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>

