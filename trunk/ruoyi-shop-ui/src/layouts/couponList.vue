<template>
  <div class="coupon">
    <!--    <van-empty v-if="couponList.length<=0" description="暂无数据" />-->
    <ul class="coupon_ul">
      <van-list
          v-model="couponPullRefresh.loading"
          :finished="couponPullRefresh.finished"
          finished-text="没有更多了"
          @load="onLoadCouponList()"
      >
        <li v-for="obj in couponPullRefresh.totalList" :class="getCouponClass(obj.o.type)">
          <div class="coupon_main">
            <div class="coupon_left">
              <h1 class="h1">
                <div  v-if="obj.o.discount_type === 0">
                  <b>{{getCurrencyType()}} </b>{{ obj.o.amount }}
                </div>
                <div v-else>
                  {{ obj.o.amount + '折' }}
                </div>
              </h1>
              <p class="p1">{{ getAmountMessage(obj.o.type, obj.o.min_point, obj.o.discount_type) }}</p>
            </div>
            <div class="coupon_right">
              <div class="coupon_right_top">
                <p class="p2">
                  <span class="span">{{ obj.o.type | getCouponTypeName }}</span>
                  {{ obj.o.name }}
                </p>
              </div>
              <div class="coupon_right_bottom">
                <div class="time">
                  <span class="span">{{ obj.o.start_time + ' - ' + obj.o.end_time }}</span>
                  <!--                  <van-button>立即使用</van-button>-->
                </div>
                <div class="p3" @click="clickDetail(obj.id)">
                  详细信息
                  <div class="i">
                    <van-icon v-if="getShowDetailById(obj.id) === false" name="arrow-up"/>
                    <van-icon v-else name="arrow-down"/>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div v-if="getShowDetailById(obj.id) === true" class="coupon_detail">
            {{ obj.o.detail }}
          </div>
        </li>
      </van-list>
    </ul>
  </div>
</template>

<script>
  import {getCurrency, getPlatFormType} from "@/api/api"
import {getCouponList} from "@/api/shop/coupon"
import {H5CouponTypeEnum} from "@/enums/couponEnum"

export default {
  name: 'CouponList',
  props: {
    h5CouponStatus: Number
  },
  mixins: [],
  components: {},
  data() {
    return {
      couponList: [],

      couponPullRefresh: {
        total: null,
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
      },

      queryParams: {
        currentPage: 1,
        pageSize: 10
      },

      showDetailObjectArray: []
    }
  },
  computed: {},

  filters: {
    getCouponTypeName(type) {
      for (const o of H5CouponTypeEnum) {
        if (o.type === type) {
          return o.name;
        }
      }
    }
  },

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
    onLoadCouponList() {
      setTimeout(() => {
        const params = {
          'h5_coupon_status': this.h5CouponStatus,
          'current_page': this.queryParams.currentPage,
          'page_size': this.queryParams.pageSize,
        };
        getCouponList(params).then(response => {
          const list = response.data.body.get_coupon_model_list;
          const total = response.data.body.total;

          for (let i = 0; i < list.length; i++) {
            const id = list[i].id + this.random(1, 100000000);
            this.couponPullRefresh.totalList.push({
              o: list[i],
              id: id
            });
            const showObj = {
              id: id,
              isShowDetail: false
            }
            this.showDetailObjectArray.push(showObj);
          }

          // 加载状态结束
          this.couponPullRefresh.loading = false;

          // 数据全部加载完成
          if (total === this.couponPullRefresh.totalList.length) {
            this.couponPullRefresh.finished = true;
          } else {
            this.queryParams.currentPage += 1;
          }

        });
      }, 500);
    },
    random(min, max) {
      return Math.floor(Math.random() * (max - min)) + min;
    },
    clickDetail(id) {
      for (const o of this.showDetailObjectArray) {
        if (o.id === id) {
          o.isShowDetail = !o.isShowDetail;
          break;
        }
      }
    },
    getShowDetailById(id) {
      for (const o of this.showDetailObjectArray) {
        if (o.id === id) {
          return o.isShowDetail;
        }
      }
    },
    getCouponClass(couponType) {
      // li postage used
      let couponClass = 'li';

      if (couponType === -1) {
        couponClass += ' postage';
      }

      // 使用状态：0->未使用；1->已使用；2->已过期；-1->已停用
      if (this.h5CouponStatus === -1) {
        couponClass += ' stopped';
      } else if (this.h5CouponStatus === 1) {
        couponClass += ' used';
      } else if (this.h5CouponStatus === 2) {
        couponClass += ' overdue';
      }

      return couponClass;
    },
    getAmountMessage(type, minPoint, discountType) {
      // discountType 优惠类型：0->固定面值满减；1->满件；2->满额
      if (type === -1) {
        return '部分特殊商品运费除外'
      } else {
        let discountTypeMessage;
        if (discountType === 0) { // 固定面值满减
          discountTypeMessage = this.getShopCurrencyName()
        } else if (discountType === 1) { // 满件折
          discountTypeMessage = '件'
        } else { // 满额折
          discountTypeMessage = this.getShopCurrencyName()
        }
        return '满' + minPoint + discountTypeMessage + '可用';
      }
    },
    go(page) {
      this.$router.push(page);
    },
    getShopCurrencyName() {
      if (getPlatFormType() !== "CN") {
        return getCurrency();
      } else {
        return "元"
      }
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.coupon_ul {
  padding: 15px;
  .li {
    background: #fff;
    margin-bottom: 10px;;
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
        background: @red-color;
      }

      .coupon_left:after {
        content: " ";
        position: absolute;
        width: 4px;
        height: 100%;
        background-size: 100% auto;
        background-image: url('~@/assets/icon/coupon_bg.png');
      }

      .coupon_right {
        flex: 1;
        min-height: 130px;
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
          background: @red-color;
          color: #fff;
          font-size: 12px;
          border-radius: 15px;
          padding: 2px 10px;
          display: inline-block;
        }
      }

      .time {
        display: flex;
        justify-content: space-between;
        align-items: center;
        color: #999;
        font-size: 13px;
        padding: 0 5px;

        .van-button {
          color: @red-color;
          border: 1px solid @red-color;
          height: 23px;
          border-radius: 15px;
          padding: 0 10px;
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

  .li.postage {
    .coupon_main {
      .coupon_left {
        background-image: linear-gradient(-30deg, #47d0ab, #48cbc6);
      }

      .coupon_right {

      }

      .h1 {
        font-size: 26px;
      }

      .p2 {
        span {
          background: #47d0ab;
        }
      }

      .time {
        .van-button {
          border: 1px solid #47d0ab;
          color: #47d0ab;
        }
      }
    }
  }

  .li.used {
    .coupon_main {
      .coupon_left {
        background-image: none;
        background-color: #bababa;
      }

      .coupon_right {
        background: url('~@/assets/icon/icon_used.png');
        background-repeat: no-repeat;
        background-position: top 10px right 5px;
        background-size: 60px auto;
      }

      .p2 {
        span {
          background: #bababa;
        }
      }

      .time {
        .van-button {
          display: none;
        }
      }
    }
  }

  .li.stopped {
    .coupon_main {
      .coupon_left {
        background-image: none;
        background-color: #bababa;
      }

      .coupon_right {
        background: url('~@/assets/icon/icon_stopped.png');
        background-repeat: no-repeat;
        background-position: top 10px right 5px;
        background-size: 60px auto;
      }

      .p2 {
        span {
          background: #bababa;
        }
      }

      .time {
        .van-button {
          display: none;
        }
      }
    }
  }

  .li.overdue {
    .coupon_main {
      .coupon_left {
        background-image: none;
        background-color: #bababa;
      }

      .p2 {
        span {
          background: #bababa;
        }
      }

      .time {
        .van-button {
          display: none;
        }
      }
    }
  }
}
</style>

