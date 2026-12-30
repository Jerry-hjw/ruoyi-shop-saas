<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="order_top">
          <span :class="{'active': active === 0}" @click="getOrder(0)">所有订单</span>
          <span :class="{'active': active === 1}" @click="getOrder(1, 0)">{{ orderStatusName1 }} {{ orderStatusObj.pending }}</span>
          <span :class="{'active': active === 2}" @click="getOrder(2, 1)">{{ orderStatusName2 }}  {{ orderStatusObj.paymented }}</span>
          <span :class="{'active': active === 3}" @click="getOrder(3, 2)">{{ orderStatusName3 }} {{ orderStatusObj.shipped }}</span>
          <span :class="{'active': active === 4}" @click="getOrder(4, 5)">{{ orderStatusName4 }} {{ orderStatusObj.received }}</span>
        </div>
        <div class="order_main">
          <div class="order_search">
            <el-input v-model="searchValue" placeholder="请输入商品名称" class="input-with-select">
              <el-button slot="append" icon="el-icon-search" @click="onSearch">搜索</el-button>
            </el-input>
          </div>
          <OrderTable
            v-if="orderListPullRefresh.totalList.length > 0"
            :order-lists="orderListPullRefresh.totalList"
            @refresh="onLoadOrderList"
          />
          <el-empty v-else description="暂无商品" />
          <el-pagination
            v-show="orderListPullRefresh.total > orderListPullRefresh.pageSize"
            background
            layout="prev, pager, next"
            :current-page.sync="orderListPullRefresh.currentPage"
            :page-size="orderListPullRefresh.pageSize"
            :total="orderListPullRefresh.total"
            @current-change="onLoadOrderList"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { getOrderStatusNumByMember } from '@/api/shop/order'
import { getCurrency, getShopType } from '@/api/api'
import { getOrderList } from '@/api/shop/order'
import OrderTable from '@/components/orderTable'
import { mapActions } from 'vuex'

export default {
  name: 'UserOrder',
  components: {
    UserMenu,
    OrderTable
  },
  props: [],
  data() {
    return {
      orderStatusName1: '待付款',
      orderStatusName2: '待发货',
      orderStatusName3: '待收货',
      orderStatusName4: '待评价',
      orderStatusObj: {
        pending: null,
        paymented: null,
        shipped: null,
        received: null,
        refundTotal: null
      },
      active: 0,
      status: -1,
      searchValue: '',
      finishedText: '',
      orderListPullRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
        currentPage: 1,
        pageSize: 4,
        total: 0
      }
    }
  },
  computed: {
  },
  watch: {
    active(val) {
      const path = this.$router.history.current.path
      this.$router.push({ path, query: { type: val }})
      this.reset()
      this.onLoadOrderList()
      // this.$router.push({
      //   query:merge(this.$route.query,{'type':val})
      // })
    }
  },
  async mounted() {
    await this.initOrderStatusNum()
    await this.onLoadOrderList()
    await this.initOrderStatusName()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    async getOrder(index, status) {
      const route = this.$route
      const path = route.path
      const query = { type: index }
      this.status = status

      if (this.active !== index) {
        this.active = index
        this.$router.replace({ path, query })
      } else {
        await this.onLoadOrderList()
      }

      // await this.onLoadOrderList()
    },
    async initOrderStatusNum() {
      // const that = this
      this.loadingOpen()
      const response = await getOrderStatusNumByMember()
      this.loadingStop()
      const orderStatusNumList = response.body.get_order_status_num_by_member_model_list
      for (let i = 0; i < orderStatusNumList.length; i++) {
        if (orderStatusNumList[i].num < 1) {
          continue
        }
        if (orderStatusNumList[i].status === 0) {
          this.orderStatusObj.pending = orderStatusNumList[i].num
        }
        if (orderStatusNumList[i].status === 1) {
          this.orderStatusObj.paymented = orderStatusNumList[i].num
        }
        if (orderStatusNumList[i].status === 2) {
          this.orderStatusObj.shipped = orderStatusNumList[i].num
        }
        // if (orderStatusNumList[i].status === 3) {
        //   this.orderStatusObj.received = orderStatusNumList[i].num
        // }
        if (orderStatusNumList[i].status === 5) {
          this.orderStatusObj.received = orderStatusNumList[i].num
        }
      }

      // const responseRefund = await getOrderRefundTotal()
      // const total = responseRefund.body.total
      // if (total && total > 0) {
      //   this.orderStatusObj.refundTotal = total
      // }
    },
    async initOrderStatusName() {
      if (getShopType() === 'HK') {
        this.orderStatusName2 = '已存仓'
        this.orderStatusName3 = '待提货'
      }
    },
    getCurrencyType() {
      return getCurrency() || 'HKD'
    },
    onSearch() {
      this.orderListPullRefresh.finished = false
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.orderListPullRefresh.loading = true
      this.orderListPullRefresh.totalList = []
      this.orderListPullRefresh.currentPage = 1
      this.onLoadOrderList()
    },
    // 初始化 订单列表
    async onLoadOrderList() {
      const paramsData = {
        'current_page': this.orderListPullRefresh.currentPage,
        'page_size': this.orderListPullRefresh.pageSize,
        'search_value': this.searchValue
      }
      this.active = Number(this.$route.query.type || this.active)
      let active = this.active
      if (active === 4) {
        active = 6
      }
      this.status = active - 1
      if (this.status !== -1) {
        paramsData.status = this.status
      }
      this.loadingOpen()
      const response = await getOrderList(paramsData)
      this.loadingStop()
      this.orderListPullRefresh.total = response.body.total_count
      const list = response.body.get_order_list_models
      this.orderListPullRefresh.totalList = list
      if (paramsData.current_page === 1) {
        if (list.length > 0) {
          this.finishedText = '没有更多了'
        } else {
          this.finishedText = ''
        }
      }
      // 加载状态结束
      this.orderListPullRefresh.loading = false

      // 数据全部加载完成
      if (list.length < this.orderListPullRefresh.pageSize) {
        this.orderListPullRefresh.finished = true
      } else {
        // this.orderListPullRefresh.currentPage += 1
      }
    },
    reset() {
      this.orderListPullRefresh.totalList = []
      this.orderListPullRefresh.currentPage = 1
      this.orderListPullRefresh.loading = false
      this.orderListPullRefresh.finished = false
      this.orderListPullRefresh.refreshing = false
      this.orderListPullRefresh.total = 0
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .order_top{
      height: 40px;
      border-bottom: 1px solid #ddd;
      span{
        font-size: 18px;
        color: #000;
        padding: 0 25px;
        border-bottom: 3px solid #fff;
        height: 100%;
        display: inline-block;
        font-weight: bold;
        margin-right: 10px;
        cursor: pointer;
      }
      span.active,
      span:hover{
        color: $redColor;
        border-bottom: 3px solid $redColor;
      }
    }
    .more-container{
      text-align: center;
      padding: 10px 0;
    }
    .order_main{
      padding-top: 20px;
      .order_search{
        width: 100%;
        max-width: 350px;
        margin-bottom: 15px;
      }
    }
  }
}
</style>
