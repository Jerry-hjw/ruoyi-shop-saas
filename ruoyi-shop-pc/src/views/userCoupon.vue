<template>
  <div class="user">

    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main">
        <div class="coupon_top">
          <span :class="{'active': active === 0}" @click="updateCoupon(0)">未使用 {{ notUseTotal || 0 }}</span>
          <span :class="{'active': active === 1}" @click="updateCoupon(1)">已使用 {{ usedTotal || 0 }}</span>
          <span :class="{'active': active === 2}" @click="updateCoupon(2)">已过期 {{ overdueTotal || 0 }}</span>
          <span :class="{'active': active === -1}" @click="updateCoupon(-1)">已停用 {{ stoppedTotal || 0 }}</span>
        </div>
        <div v-if="couponPullRefresh.totalList.length > 0" class="coupon">
          <ul class="coupon_ul">
            <li v-for="(obj,i) in couponPullRefresh.totalList" :key="i" class="li" :class="getCouponClass(obj.o.type)">
              <div class="coupon_main">
                <div class="coupon_left">
                  <h1 class="h1">
                    <div v-if="obj.o.discount_type === 0">
                      <b>{{ getCurrencyType() }}</b>{{ obj.o.amount }}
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
                      <!-- <el-button size="mini" round>立即使用</el-button> -->
                    </div>
                    <div class="p3 couponDetail" @click="clickDetail(obj.id)">
                      详细信息
                      <div class="i">
                        <i v-if="getShowDetailById(obj.id) === false" class="el-icon-arrow-up" />
                        <i v-else class="el-icon-arrow-down" />
                      </div>

                    </div>
                  </div>

                </div>
              </div>
              <div v-if="getShowDetailById(obj.id) === true" class="coupon_detail">
                {{ obj.o.detail }}
              </div>
            </li>
          </ul>
        </div>
        <el-empty v-else description="暂无数据" />
        <el-pagination
          v-show="couponPullRefresh.total > queryParams.pageSize"
          background
          layout="prev, pager, next"
          :current-page.sync="queryParams.currentPage"
          :page-size="queryParams.pageSize"
          :total="couponPullRefresh.total"
          @current-change="onLoadCouponList"
        />
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { getCurrency, getShopType } from '@/api/api'
import { H5CouponTypeEnum } from '@/enums/couponEnum'
import { getCouponCount, getCouponList } from '@/api/shop/coupon'
import { mapActions } from 'vuex'

export default {
  name: 'UserCoupon',
  components: {
    UserMenu
  },
  filters: {
    getCouponTypeName(type) {
      for (const o of H5CouponTypeEnum) {
        if (o.type === type) {
          return o.name
        }
      }
    }
  },
  props: [],
  data() {
    return {
      active: 0,
      notUseTotal: null,
      usedTotal: null,
      overdueTotal: null,
      stoppedTotal: null,
      couponPullRefresh: {
        total: 0,
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false
      },
      queryParams: {
        currentPage: 1,
        pageSize: 10
      },
      showDetailObjectArray: []
    }
  },
  computed: {
  },
  async mounted() {
    await this.initCouponCount()
    await this.onLoadCouponList()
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
    getCurrencyType() {
      return getCurrency() || 'HKD'
    },
    async updateCoupon(index) {
      this.active = index
      this.reset()
      await this.onLoadCouponList()
    },
    async initCouponCount() {
      const notUse = this.initCouponCountParams(0)
      const responsenotUse = await getCouponCount(notUse)
      this.notUseTotal = responsenotUse.body.total

      const used = this.initCouponCountParams(1)
      const responseused = await getCouponCount(used)
      this.usedTotal = responseused.body.total

      const overdue = this.initCouponCountParams(2)
      const responseoverdue = await getCouponCount(overdue)
      this.overdueTotal = responseoverdue.body.total

      const stopped = this.initCouponCountParams(-1)
      const responsestopped = await getCouponCount(stopped)
      this.stoppedTotal = responsestopped.body.total
    },
    initCouponCountParams(status) {
      return {
        'h5_coupon_status': status
      }
    },
    reset() {
      this.couponPullRefresh = {
        total: null,
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false
      }
      this.queryParams = {
        currentPage: 1,
        pageSize: 10
      }
      this.showDetailObjectArray = []
    },
    async onLoadCouponList() {
      // alert('当前页：' + this.params.currentPage);
      const params = {
        'h5_coupon_status': this.active,
        'current_page': this.queryParams.currentPage,
        'page_size': this.queryParams.pageSize
      }
      this.loadingOpen()
      const response = await getCouponList(params)
      this.loadingStop()
      const list = response.body.get_coupon_model_list
      const total = response.body.total
      this.couponPullRefresh.total = total
      const data = []
      for (let i = 0; i < list.length; i++) {
        // this.couponPullRefresh.totalList.push(list[i])
        const id = list[i].id + this.random(1, 100000000)
        data.push({
          o: list[i],
          id: id
        })

        const showObj = {
          id: id,
          isShowDetail: false
        }
        this.showDetailObjectArray.push(showObj)
      }
      this.couponPullRefresh.totalList = data

      // 加载状态结束
      this.couponPullRefresh.loading = false

      // 数据全部加载完成
      if (total === this.couponPullRefresh.totalList.length) {
        this.couponPullRefresh.finished = true
      } else {
        // this.queryParams.currentPage += 1
      }
    },
    random(min, max) {
      return Math.floor(Math.random() * (max - min)) + min
    },
    getCouponClass(couponType) {
      // li postage used
      let couponClass = 'li'

      if (couponType === -1) {
        couponClass += ' postage'
      }

      // 使用状态：0->未使用；1->已使用；2->已过期；-1->已停用
      if (this.h5CouponStatus === -1) {
        couponClass += ' stopped'
      } else if (this.h5CouponStatus === 1) {
        couponClass += ' used'
      } else if (this.h5CouponStatus === 2) {
        couponClass += ' overdue'
      }

      return couponClass
    },
    getAmountMessage(type, minPoint, discountType) {
      // discountType 优惠类型：0->固定面值满减；1->满件；2->满额
      if (type === -1) {
        return '部分特殊商品运费除外'
      } else {
        let discountTypeMessage
        if (discountType === 0) { // 固定面值满减
          discountTypeMessage = this.getShopCurrencyName()
        } else if (discountType === 1) { // 满件折
          discountTypeMessage = '件'
        } else { // 满额折
          discountTypeMessage = this.getShopCurrencyName()
        }

        return '满' + minPoint + discountTypeMessage + '可用'
      }
    },
    getShopCurrencyName() {
      if (getShopType() === 'HK') {
        return getCurrency()
      } else {
        return '元'
      }
    },
    getShowDetailById(id) {
      for (const o of this.showDetailObjectArray) {
        if (o.id === id) {
          return o.isShowDetail
        }
      }
    },
    clickDetail(id) {
      for (const o of this.showDetailObjectArray) {
        if (o.id === id) {
          o.isShowDetail = !o.isShowDetail
          break
        }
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
  .more-container{
    text-align: center;
    padding:  15px 0;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .coupon_top{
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
    .coupon{
      padding-top: 20px;
      .coupon_ul{
        display: grid;
        grid-template-columns:1fr 1fr;
        gap: 10px;
        .li{
          background: #fff;
          border: 1px solid #f0f0f0;
          .coupon_main{
            display: flex;
            justify-content: space-between;
            .coupon_left{
              position: relative;
              width: 150px;
              display: flex;
              flex-flow: column;
              text-align: center;
              justify-content: center;
              align-content: center;
              color: #fff;
              background: #f7575e;
              margin-left: -2px;
            }
            .coupon_left:after{
              content: " ";
              position: absolute;
              width: 4px;
              height: 100%;
              background-size: 100% auto;
              background-image: url('~@/assets/icons/coupon_bg.png');
            }
            .coupon_right{
              flex: 1;
              min-height: 130px;
              display: flex;
              flex-flow: column;
              justify-content: space-between;
              .coupon_right_top{
                flex:1;
                padding: 5px 5px 0;
              }
            }
            .h1{
              font-size: 22px;
              font-weight: normal;
              b{
                font-size: 16px;
                margin: 0 2px;
              }
            }
            .p1{
              font-size: 15px;
              margin: 0 auto;
              width: 80%;
            }
            .p2{
              font-size: 16px;
              color: #333;
              padding-bottom: 10px;
              .span{
                background: #f7575e;
                color: #fff;
                font-size: 12px;
                border-radius: 15px;
                padding: 2px 10px;
                display: inline-block;
              }
            }
            .time{
              display: flex;
              justify-content: space-between;
              align-items: center;
              color: #999;
              font-size: 13px;
              padding: 0 5px;
              .van-button{
                color: #f7575e;
                border:1px solid #f7575e;
                height: 23px;
                border-radius: 15px;
                padding: 0 10px;
                font-size: 12px;
              }
            }
            .p3{
              display: flex;
              justify-content: space-between;
              align-items: center;
              color: #999;
              font-size: 13px;
              border-top: 1px solid #f0f0f0;
              border-bottom: 1px solid #f0f0f0;
              margin-top: 5px;
              padding:5px;
              .i{
                background:#ddd ;
                color: #fff;
                font-size: 12px;
                border-radius: 50%;
                display: flex;
                justify-content: center;
                align-items: center;
                padding: 2px;
              }
            }
            .el-button:active,
            .el-button:hover,
            .el-button:focus{
              color: #fa5d6d;
              border-color: #fa5d6d;
              background: #fff0f1;
            }
          }
          .coupon_detail{
            padding: 5px 10px;
            color: #999;
            font-size: 14px;
          }
        }
        .li.postage{
          .coupon_main{
            .coupon_left{
              background-image:linear-gradient(-30deg, #47d0ab, #48cbc6);
            }
            .coupon_right{

            }
            .h1{
              font-size: 26px;
            }
            .p2{
              span{
                background: #47d0ab;
              }
            }
            .time{
              .van-button{
                border:1px solid #47d0ab;
                color: #47d0ab;
              }
            }
          }
        }
        .li.used{
          .coupon_main{
            .coupon_left{
              background-image:none;
              background-color:#bababa;
            }
            .coupon_right{
              background: url('~@/assets/icons/icon_used.png');
              background-repeat: no-repeat;
              background-position: top 10px right 5px;
              background-size: 60px auto;
            }
            .p2{
              span{
                background: #bababa;
              }
            }
            .time{
              .van-button{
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
        background: url('~@/assets/icons/icon_stopped.png');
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
    }
  }
  .couponDetail{
    cursor: pointer;
  }
}
</style>
