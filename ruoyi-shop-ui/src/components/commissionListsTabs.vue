<template>
  <div>
    <van-nav-bar
        class="header"
        title="佣金明细"
        left-text="" left-arrow @click-left="back"
    />
    <van-cell title="选择日期区间" :value="date" @click="show = true"/>
    <van-pull-refresh @refresh="onRefresh" v-model="loading">
      <van-list v-model="allCommissionListRefresh.loading"
                :finished="allCommissionListRefresh.finished"
                finished-text="没有更多了"
                @load="onLoadAllCommissionListList">
        <ul>
          <li v-for="obj in allCommissionListRefresh.totalList">
            <div class="order-container">
              <div class="address-container flexContainer flexCenter" @click="toDetailPage(obj)">
                <div class="order-detail-top flexAuto">
                  <!--            <div class="order-detail-top-name"><span>购物佣金</span></div>-->
                  <div class="order-detail-top-address" style="color: #9C0006;margin: 10px;font-size: 17px">
                    <template>{{ obj.project | projectFormat }}</template>
                  </div>
                  <div class="order-detail-top-address">{{ obj.create_time }}</div>
                </div>
                <div class="flexContainer flexCenter commission-detail-list-amount">
                  {{ obj.type === 0 ? '+' + obj.deposited_amount : obj.withdraw_amount }}
                </div>
              </div>
            </div>
          </li>
        </ul>
      </van-list>
    </van-pull-refresh>

    <van-calendar v-model="show"
                  type="range"
                  @confirm="onConfirm"
                  allow-same-day
                  :min-date="minDate"
                  :max-date="maxDate"/>
  </div>
</template>

<script>
import {getCommissionList} from "@/api/shop/commission.js"
import {getCurrency} from "@/api/api"

export default {

  name: 'commissionLists',

  mixins: [],

  components: {},

  props: {status: Number},

  data() {
    return {
      minDate: new Date(2000, 0, 1),
      maxDate: new Date(2100, 0, 1),
      show: false,
      radio: '1',
      date: '',
      start: null,
      end: null,
      commissionList: [],
      allCommissionListRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
        currentPage: 1,
        pageSize: 8,
      },
      loading: false,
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

  filters: {
    projectFormat(project) {
      if (project === 4) {
        return '交易分润'
      } else if (project === 5) {
        return '利润提现'
      } else if (project === 12) {
        return '提现退回'
      } else if (project === 22) {
        return '加盟商结算'
      } else {
        return '佣金调整'
      }
    }
  },
  methods: {
    getCurrencyType() {
      return getCurrency();
    },
    onRefresh() {
      // 清空列表数据
      this.allCommissionListRefresh.finished = false;
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.loading = true;
      this.allCommissionListRefresh.loading = true;
      this.allCommissionListRefresh.totalList = [];
      this.allCommissionListRefresh.currentPage = 1;
      this.onLoadAllCommissionListList();
    },
    formatDate(date) {
      return `${date.getFullYear()}-${date.getMonth() + 1}-${date.getDate()}`;
    },
    onConfirm(date) {
      const [start, end] = date;
      this.show = false;
      this.start = `${this.formatDate(start)}`;
      this.end = `${this.formatDate(end)}`;
      this.date = `${this.formatDate(start)} ~ ${this.formatDate(end)}`;
      this.refreshCommissionListList();
    },
    onLoadAllCommissionListList() {
      setTimeout(() => {
        this.getCommissionList();
      }, 500);
    },
    refreshCommissionListList() {
      this.allCommissionListRefresh.totalList = [];
      setTimeout(() => {
        this.getCommissionList();
      }, 500);
    },
    getCommissionList() {
      const paramsData = {
        "current_page": this.allCommissionListRefresh.currentPage,
        "page_size": this.allCommissionListRefresh.pageSize,
        "status": this.status,
        "start": this.start,
        "end": this.end
      };
      getCommissionList(paramsData).then(response => {
        const list = response.data.body.get_commission_list_models;
        const total = response.data.body.total;

        for (let i = 0; i < list.length; i++) {
          this.allCommissionListRefresh.totalList.push(list[i]);
        }
        // 加载状态结束
        this.allCommissionListRefresh.loading = false;
        this.loading = false;
        // 数据全部加载完成
        if (total === this.allCommissionListRefresh.totalList.length) {
          this.allCommissionListRefresh.finished = true;
        } else {
          this.allCommissionListRefresh.currentPage += 1;
        }
      });
    },
    back() {
      this.$router.back()
    },
    add() {
      this.$router.push('/verifiedEdit')
    },
    toDetailPage(obj) {
      let isWithdraw;
      let type;
      if (obj.project === 4) {
        type = 'distribute'
        isWithdraw = false
      } else if (obj.project === 22) {
        type = 'alliance'
        isWithdraw = false
      } else if (obj.project === 1 && obj.withdraw_amount) {
        console.log('obj.withdraw_amount -->'+obj.withdraw_amount)
        console.log('obj.deposited_amount '+obj.deposited_amount)
        type = 'distribute'
        isWithdraw = true
      }else if (obj.project === 1 && obj.deposited_amount) {
        console.log('obj.deposited_amount--> '+obj.deposited_amount)
        console.log('obj.withdraw_amount '+obj.withdraw_amount)

        type = 'distribute'
        isWithdraw = false
      }else {
        type = null
        isWithdraw = true
      }

      this.$router.push({
        path: '/commissionDetail',
        query: {
          id: obj.id,
          isWithdraw: isWithdraw,
          type: type,
          original_no: obj.original_no,
          remark: obj.remark||'',
          approve_time: obj.approve_time||'',
          deposited_amount: obj.deposited_amount||'',
          withdraw_amount: obj.withdraw_amount||''
        }
      })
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
  padding: 20px;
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

.address-handle {
  font-size: 12px;

  img {
    width: 17px;
    margin-right: 5px;
  }
}

.address-handle-btn {
  margin-right: 15px;
}

.order-detail-bottom {
  font-size: 12px;
}

.cart-header-right {
  color: #fff;
}

.commission-detail-list-amount {
  font-size: 22px;
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>

