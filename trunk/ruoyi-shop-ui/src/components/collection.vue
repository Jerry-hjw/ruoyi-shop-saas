<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="收藏"
      left-text=""
      left-arrow
      @click-left="back"
    />
    <div class="order-container">
      <p class="collection_p1">共收藏 <b>{{ allCollectTotal }}</b> 件商品</p>
      <div class="collection-tab">
        <!-- 0普通、1精选、2限时 -->
        <van-tabs v-model="active" @click="onClickTab">
          <van-tab title="全部">
            <div class="information_content">
              <collection-list
                :key="timer"
                :type="Number(-1)"
                v-on:updateAllCollectTotal="updateAllCollectTotal($event)"
              />
            </div>
          </van-tab>
          <van-tab title="普通">
            <div class="information_content">
              <collection-list
                :key="timer"
                :type="Number(0)"
                v-on:updateAllCollectTotal="updateAllCollectTotal($event)"
              />
            </div>
          </van-tab>
          <van-tab title="精选活动">
            <div class="information_content">
              <collection-list
                :key="timer"
                :type="Number(1)"
                v-on:updateAllCollectTotal="updateAllCollectTotal($event)"
              />
            </div>
          </van-tab>
          <van-tab title="秒杀活动">
            <div class="information_content">
              <collection-list
                :key="timer"
                :type="Number(2)"
                v-on:updateAllCollectTotal="updateAllCollectTotal($event)"
              />
            </div>
          </van-tab>
        </van-tabs>
      </div>
    </div>
  </div>
</template>

<script>
  import {getCollectionTotal} from "@/api/shop/collection"
  import CollectionList from "@/layouts/collectionList"
  import {Dialog} from 'vant';
  import {getCurrency} from "@/api/api"

  const coupon = {
    available: 1,
    condition: '无使用门槛\n最多优惠12元',
    reason: '',
    value: 150,
    name: '优惠券名称',
    startAt: 1489104000,
    endAt: 1514592000,
    valueDesc: '1.5',
    unitDesc: '元',
  };

  export default {

    name: 'collection',

    mixins: [],

    components: {
      CollectionList
    },

    props: {},

    data() {
      return {
        checked: true,
        value: 1,
        checked2: false,
        value2: 1,
        chosenCoupon: -1,
        coupons: [coupon],
        disabledCoupons: [coupon],
        showList: false,
        active: 0,

        allCollectTotal: null,
        timer: new Date().getTime(),
      }
    },

    computed: {},

    watch: {},

    created() {
      this.getCollectionTotal();
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      getCollectionTotal() {
        getCollectionTotal({}).then(response => {
          this.allCollectTotal = response.data.body.all_collect_total;
        });
      },
      onClickTab(active) {
        // 用於刷新子組件
        this.timer = new Date().getTime();
      },
      back() {
        this.$router.back()
      },
      updateAllCollectTotal(allCollectTotal) {
        this.allCollectTotal = allCollectTotal;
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
    width: 33%;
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
    margin: 0px 15px 10px;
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

  .collection-btn {
    padding: 0 10px;
  }

  .init-address {
    padding: 1px 5px;
    color: #fe6f61;
    border-radius: 10px;
    font-size: 12px;
    border: 1px solid #fe6f61;
    display: inline-block;
  }

  .collection-amount {
    align-items: center;
    display: inline-block;
  }

  .goods-amount {
    color: #ee0a24;
    font-size: 16px;
    line-height: 20px;
    margin-right: 5px;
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

  .collection_p1 {
    font-size: 15px;
    color: #666;
    margin: 10px;
  }

  .collection-tab {
    margin-bottom: 15px;
    border-radius: 10px;
    overflow: hidden;
  }

  @media screen and (max-width: 320px) {
    .cart-btn {
      width: 25%;
    }
  }
</style>

