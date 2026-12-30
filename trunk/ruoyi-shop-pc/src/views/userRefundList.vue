<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="order_top">
          <span :class="{'active': active === -1}" @click="getOrder(-1)">全部</span>
          <span :class="{'active': active === 0}" @click="getOrder(0)">待审批</span>
          <span :class="{'active': active === 1}" @click="getOrder(1)">待入库</span>
          <span :class="{'active': active === 2}" @click="getOrder(2)">待退款</span>
          <span :class="{'active': active === 3}" @click="getOrder(3)">已完成</span>
        </div>
        <div class="order_main">
          <!-- <div class="order_search">
            <el-input v-model="searchValue" placeholder="请输入商品名称" class="input-with-select">
              <el-button slot="append" icon="el-icon-search" @click="onSearch">搜索</el-button>
            </el-input>
          </div> -->

          <table v-if="orderListPullRefresh.totalList.length > 0" cellspacing="0">
            <thead>
              <tr>
                <td colspan="2">商品详细</td>
                <td width="80">售价</td>
                <td width="80">数量</td>
                <td width="140">退款金额</td>
                <td width="120">订单状态</td>
              </tr>
            </thead>
            <tbody>
              <template v-for="(item,indexw) in orderListPullRefresh.totalList">
                <tr :key="indexw" class="tr_title">
                  <td colspan="7" style="margin-top:20px">
                    <div class="title">
                      <!-- <span class="span_1">
                        <template v-if="item.warehouse_type==0">保税仓</template>
                        <template v-if="item.warehouse_type==1">国内仓</template>
                        <template v-if="item.warehouse_type==2">海外仓</template>
                      </span> -->
                      <!-- <span class="span_2">订单号：{{ item.order_sn }}</span> -->
                      <span class="span_2">下单时间：{{ item.refund_date }}</span>
                    </div>

                  </td>
                </tr>
                <template v-for="(i,index) in item.order_product_list">
                  <tr :key="`${indexw}${index}0`">
                    <td>
                      <el-image class="img" :src="i.pic | getImg">
                        <div slot="error" class="image-slot">
                          <img src="~@/assets/icons/noPicture.png" alt="">
                        </div>
                      </el-image>
                    </td>
                    <td class="left">
                      <p class="p" @click="toShopdetail(i,item.warehouse_type)">
                        {{ i.name }}
                      </p>
                      
                    </td>
                    <td>
                      <!-- <s>{{ i.price }}</s> -->
                      {{ `${getCurrencyType()} ${i.price}` }}
                    </td>
                    <td>{{ i.count }}</td>
                    <td v-if="index==0" :rowspan="item.order_product_list.length">
                      {{ `${getCurrencyType()} ${item.return_amount}` }}
                      <!-- <div class="span1">(含运/税费:25.74)</div> -->
                    </td>
                    <td v-if="index==0" :rowspan="item.order_product_list.length">
                      <span class="span2">{{ item.status | getRefundStatusName }}</span>
                      <span class="span3" @click="checkRefund(item.id)">订单详情</span>
                    </td>
                  </tr>
                </template>

              </template>
            </tbody>
          </table>
          <el-empty v-else description="暂无数据" />
          <el-pagination
            v-show="orderListPullRefresh.total > orderListPullRefresh.pageSize"
            background
            layout="prev, pager, next"
            :current-page.sync="orderListPullRefresh.currentPage"
            :page-size="orderListPullRefresh.pageSize"
            :total="orderListPullRefresh.total"
            @current-change="onLoadRefundList"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { getCurrency } from '@/api/api'
import { getOrderRefundList } from '@/api/shop/refund'
import { mapActions } from 'vuex'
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
  components: {
    UserMenu
  },
  filters: {
    getRefundStatusName(status) {
      for (const o of refundStatusEnum) {
        if (o.status === status) {
          return o.name
        }
      }
    }
  },
  props: [],
  data() {
    return {
      active: -1,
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
      this.onLoadRefundList()
      // this.$router.push({
      //   query:merge(this.$route.query,{'type':val})
      // })
    }
  },
  async mounted() {
    await this.onLoadRefundList()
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
      this.active = index
      this.$router.replace({ path, query })
      // await this.onLoadRefundList()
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
      this.onLoadRefundList()
    },
    // 初始化 订单列表
    async onLoadRefundList() {
      const paramsData = {
        'current_page': this.orderListPullRefresh.currentPage,
        'page_size': this.orderListPullRefresh.pageSize,
        'show_refund_status': this.active
      }
      this.loadingOpen()
      const response = await getOrderRefundList(paramsData)
      this.loadingStop()
      this.orderListPullRefresh.total = response.body.total
      const list = response.body.order_refund_model_list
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
      this.orderListPullRefresh.total = 0
      this.orderListPullRefresh.loading = false
      this.orderListPullRefresh.finished = false
      this.orderListPullRefresh.refreshing = false
    },
    checkRefund(id) {
      this.$router.push('/user/order/refund/detail?id=' + id)
    },
    toShopdetail(obj ,warehouseType){
      var _warehouseType = warehouseType
      if(obj.activity_type === 1){
        this.$router.push({ path: '/productDetailsActivity/' + _warehouseType + '/' + obj.activity_product_id });
      }else if(obj.activity_type === 2){
        this.$router.push({ path: '/productDetailsSeckill/'+ _warehouseType + '/' + obj.seckill_product_id });
      }else{
        this.$router.push({ path: '/productDetails/' + _warehouseType + '/' + obj.product_id });
      }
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
    table{
        width: 100%;
        thead{
          tr{
            td{
              background: #f5f5f5;
              font-size: 14px;
              color: #000;
              text-align: center;
              padding: 10px 0;
            }
          }
        }
        tbody{
          tr{
            td{
              border: 1px solid #ddd;
              border-left: 0px;
              border-top: 0px;
              padding: 10px;
              font-size: 14px;
              color: #000;
              text-align: center;
            }
            td:nth-child(1){
              border-left: 1px solid#ddd;
              border-right: 0px;
            }
            td:nth-child(2){
              border-right: 0px;
            }
            td:nth-child(3){
              border-right: 0px;
            }
            .left{
              text-align: left;
              .p{
                cursor: pointer;
              }
            }
            .img{
              display: inline-block;
              width: 100px;
              height: 100px;
              img{
                width: 100%;
                height: 100%;
              }
            }
            .span1{
              color: #999;
              display: block
            }
            .span2{
              color: $redColor;
              
              margin-bottom: 5px;
              display: block;
            }
            .span3{
              cursor: pointer;
              display: block;
              text-decoration: underline;
            }
            .el-button{
              margin: 5px 0;
              border-radius: 20px;
              padding-top: 8px;
              padding-bottom: 8px;
            }
            s{
              color: #999;
              display: block;
            }
          }
          .tr_title{
            td{
              border: 0px;
              padding: 0px;
              text-align: left;
            }
            td:nth-child(1){
              border-left: 0px
            }
            .title{
              border: 1px solid #ddd;
              margin-top: 20px;
              background: #f5f5f5;
              padding: 10px 20px;
              font-size: 14px;
              span{
                margin-right: 15px;
              }
              .span_1{
                color: #000;
                font-weight: bold;
              }
              .span_2{
                color: #666;
              }
            }
          }

        }
      }
  }
}
</style>
