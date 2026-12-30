<template>
  <div class="order">
    <ul v-show="isHasData === true" class="order_ul">
      <van-list
        v-model="refundPullRefresh.loading"
        :finished="refundPullRefresh.finished"
        finished-text="没有更多了"
        @load="onLoadRefundList()"
      >
        <li class="li" v-for="item in refundPullRefresh.totalList" @click="checkRefund(item.id)">
          <div class="order_top">
            <span class="span1">{{ item.refund_date }}</span>
            <span class="span2">{{ item.status | getRefundStatusName }}</span>
          </div>
          <ul class="order_shop">
            <li v-for="productItem in item.order_product_list" @click="">
              <div class="img">
                <van-image
                  :src="getImg(productItem.pic)"
                  :error-icon="defaultIcon"
                />
              </div>
              <div class="order_text">
                <div class="order_text_left">
                  <h1 class="h1">
                    {{ productItem.name }}
                  </h1>
                  <h1 class="h1">
                    {{ productItem.sp_data }}
                  </h1>
                </div>
                <div class="order_text_right">
                  <h1 class="h1">
                    {{ getCurrencyType()+ ' ' + productItem.price }}
                  </h1>
                  <p class="p1">
                    X{{ productItem.count }}
                  </p>
                </div>
              </div>
            </li>
          </ul>
          <div class="order_bottom">
          <span class="span1">
            共<b>{{ getProductTotal(item.order_product_list) }}</b>件 <span
            class="span2">{{ '退款金额 ' + getCurrencyType()+ ' ' + item.return_amount }}</span>
          </span>
          </div>
        </li>
      </van-list>
    </ul>
    <van-empty v-show="isHasData === false" description="暂无退款清单"/>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api"
import {getImgUrl} from "@/api/api.js"
import {getOrderRefundList} from "@/api/shop/refund"
import defaultIcon from "@/assets/icon/noPicture.jpg";

const refundStatusEnum = [
  {
    status: 0,
    name: '审核中'
  },
  {
    status: 1,
    name: '审核通过'
  },
  {
    status: 2,
    name: '商品寄回'
  },
  {
    status: 3,
    name: '审核拒绝'
  },
  {
    status: 4,
    name: '退款失败'
  },
  {
    status: 5,
    name: '退款成功'
  },
  {
    status: 6,
    name: '待退款'
  }
]

export default {
  name: 'OrderRefundList',

  props: {
    showRefundStatus: Number
  },

  mixins: [],

  components: {},

  data() {
    return {
      defaultIcon: defaultIcon,

      refundList: [],

      refundPullRefresh: {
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

      isHasData: true
    }
  },

  computed: {},

  watch: {},

  filters: {
    getRefundStatusName(status) {
      for (const o of refundStatusEnum) {
        if (o.status === status) {
          return o.name;
        }
      }
    }
  },

  created() {
  },

  mounted() {
  },

  destroyed() {
  },
  methods: {
    checkRefund(id) {
      this.$router.push('/refundDetail/' + id);
    },
    getCurrencyType() {
      return getCurrency();
    },
    onLoadRefundList() {
      this.isHasData = true;
      setTimeout(() => {
        // alert(this.queryParams.currentPage);
        const params = {
          'show_refund_status': this.showRefundStatus,
          'current_page': this.queryParams.currentPage,
          'page_size': this.queryParams.pageSize,
        };
        getOrderRefundList(params).then(response => {
          console.log('getOrderRefundList response', response);
          const list = response.data.body.order_refund_model_list;
          const total = response.data.body.total;

          for (let i = 0; i < list.length; i++) {
            this.refundPullRefresh.totalList.push(list[i]);
          }
          if (this.refundPullRefresh.totalList && this.refundPullRefresh.totalList.length === 0) {
            this.isHasData = false;
          }

          // 加载状态结束
          this.refundPullRefresh.loading = false;

          // 数据全部加载完成
          if (total === this.refundPullRefresh.totalList.length) {
            this.refundPullRefresh.finished = true;
          } else {
            this.queryParams.currentPage += 1;
          }
        });
      }, 500);
    },
    getProductTotal(productList) {
      let total = 0;
      for (const o of productList) {
        total += Number(o.count);
      }
      return total;
    },
    getProductTotalPrice(productList) {
      let totalPrice = 0;
      for (const o of productList) {
        totalPrice += o.price * Number(o.count);
      }
      return totalPrice;
    },
    go(obj) {
      this.$router.push({path: '/refundOrderDetail/' + obj.order_id + "/" + obj.id});
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.order_ul {
  padding: 15px;

  .li {
    border-radius: 15px;
    background: #fff;
    box-shadow: 0px 0px 8px #e6e6e6;
    margin-bottom: 10px;;

    .order_top {
      padding: 10px;
      border-bottom: 1px solid #f0f0f0;
      font-size: 14px;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .span1 {
        color: #bbb;
      }

      .span2 {
        color: @red-color;
      }
    }

    .order_shop {
      li {
        border-bottom: 1px solid #f0f0f0;
        width: 100%;
        padding: 10px;
        display: flex;

        .img {
          width: 80px;
          height: 80px;
          margin-right: 10px;
          overflow: hidden;
          border-radius: 10px;
          position: relative;

          /deep/ .van-image {
            width: 100%;
            height: 100%;
            position: absolute;
            left: 0;
            top: 0;

            .van-icon__image {
              width: 100%;
              height: 100%;
            }
          }

          img {
            width: 100%;
            height: 100%;
            object-fit: contain;
            background: url('~@/assets/icon/noPicture.jpg');
            background-size: cover;
            background-position: center;
          }
        }

        .order_text {
          flex: 1;
          display: flex;

          .order_text_left {
            flex: 1
          }

          .order_text_right {
            text-align: right;
          }

          .h1 {
            font-size: 15px;
            color: #333;
            margin-bottom: 10px;
            font-weight: normal;
          }

          .p1 {
            color: #999;
          }
        }
      }

    }

    .order_bottom {
      display: flex;
      padding: 5px 15px;
      justify-content: space-between;
      align-items: center;

      .span1 {
        color: #999;

        b {
          font-weight: normal;
          color: #333;
          margin: 0 5px;
        }

        .span2 {
          margin-left: 5px;
          color: #333;
        }
      }

      .van-button {
        height: 35px;
        border-radius: 7px;
        background: @red-color3;
        color: #fff;
      }

      .van-button--plain {
        color: #333;
        border: 1px solid #cfcfcf;
        border-radius: 7px;
        background: #fff;

      }
    }
  }

}

</style>

