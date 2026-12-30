<template>
  <div class="orderDetail">
    <div class="layout">
      <div class="orderDetail_top">
        当前位置： <span class="" >个人中心</span>> <span class="span1" @click="go('/user/order')">我的订单</span>> <span class="span2">物流信息</span>
      </div>
      <div class="orderDetail_title">
        物流信息
      </div>
      <div  v-if="list.length > 0">
        <el-tabs v-model="active">
          <el-tab-pane v-for="(item, index) in activities" v-show="item.nu && item.nu != null" :key="index" :label="item.nu">{{ item.nu }}</el-tab-pane>
        </el-tabs>
        <div class="address-container" v-if="orderFollow && orderFollow != null">
          <el-timeline>
            <el-timeline-item
              v-for="(activity, index) in orderFollow"
              :key="index"
              :timestamp="activity.time"
              color="#0bbd87"
              size="large"
            >
              {{ activity.context }}
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
      <div v-else>
        <el-timeline>
            <el-timeline-item
              v-for="(activity, index) in activities"
              :key="index"
              :timestamp="activity.time"
              color="#0bbd87"
              size="large"
            >
              {{ activity.context }}
            </el-timeline-item>
          </el-timeline>
      </div>

    </div>
  </div>

</template>

<script>
import { mapActions } from 'vuex'
import { orderFollow } from '@/api/shop/order'
export default {
  name: 'OrderFollow',
  components: {
  },
  props: [],
  data() {
    return {
      list: [],
      orderFollow: null,
      active: null,
      activities: [
        {
          context: '商家正在拣货中',
          time: '......'
        }
      ]
    }
  },
  computed: {
  },
  watch: {
    active: function(index) {
      if (this.list[index]) {
        this.orderFollow = JSON.parse(this.list[index].data)
      }
    }
  },
  async mounted() {
    await this.initOrderFollow()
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
    async initOrderFollow() {
      var id = this.$route.query.id
      const response = await orderFollow({ id: id })
      const list = response.body.kuaidi_response_list
      for (var i = 0; i < list.length; i++) {
        if (list[i].nu && list[i].nu != null) {
          this.list.push(list[i])
        }
      }
      if (this.list.length > 0) {
        this.active = 0
      }
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.orderDetail::v-deep{
  background: #fff;
  padding-bottom: 50px;
  .orderDetail_top{
    padding-top: 30px;
    font-size: 15px;
    color: #999;
    letter-spacing: .5px;
    margin-bottom: 25px;
    .span2{
      color: #000;
      display: inline-block;
    }
    .span1{
      cursor: pointer;
      text-decoration:underline;
      color:#555;
    }
    span{
      margin: 0 5px;
    }
  }
  .orderDetail_title{
    font-size: 24px;
    color: #000;
    margin-bottom: 20px;
  }
  .border{
    border: 1px solid #ddd;
    padding: 25px;
    margin-bottom: 15px;
    background: #fff;
  }
  .orderDetail_state{
    display: flex;
    align-items: center;
    font-size: 16px;
    color: #000;
    i{
      width: 45px;
      height: 45px;
      display: inline-block;
      background: url(~@/assets/icons/icon_success.png);
      background-position: center center;
      background-size: contain;
      background-repeat: no-repeat;
      display: inline-block;
      margin-right: 20px;
    }

  }
  .orderDetail_progress{
    .orderDetail_progress_top{
      margin-bottom: 20px;
      span{
        font-size: 16px;
        color: #999;
        margin-right: 40px;
        display: inline-block;
        i{
          width: 15px;
          height: 15px;
          display: inline-block;
          background: #999;
          border-radius: 50%;
          vertical-align: middle;
          margin-top: -2px;
          margin-right: 5px;
        }
      }
      span.actvie{
        color: #0bc261;
        i{
          background-image: url(~@/assets/icons/icon_success.png);
          background-size: contain;
          background-color: transparent;
        }
      }
    }
    .p1{
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
      .span{
        color: $redColor;
      }
    }
  }
  .orderDetail_info{
    .p1{
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
    }
  }
  .orderDetail_table{
    margin-bottom: 15px;
    width: 100%;
    border-collapse:separate;
    border-spacing:0px 15px;
    thead{
      tr{

        th{
          border: 1px solid #ddd;
          border-left: 0px;
          color: #999;
          font-size: 15px;
          padding:10px 0;
          font-weight: normal;
        }
        th:nth-child(1){
          border-left: 1px solid #ddd;
        }
      }

    }
    tbody{
      tr{
        border: 1px solid #ddd;
        td{
          text-align: center;
          margin-top: 50px;
          border-top: 1px solid #ddd;
          border-bottom: 1px solid #ddd;
          padding: 10px;
        }
        td:nth-child(1){
          border-left: 1px solid #ddd;
        }
        td:nth-last-child(1){
          border-right: 1px solid #ddd;
        }
        .info{
          display: flex;
          align-items: center;
          text-align: left;
          .img{
            border: 1px solid #ddd;
            margin-right: 10px;
            width: 80px;
            height: 80px;
            img{
              width: 100%;
              height: 100%;
              object-fit: contain;
            }
          }
        }
      }
    }
  }
  .orderDetail_price{
    background: #f7f7f7;
    .p1{
      color: #333;
      font-size: 14px;
      margin-bottom: 15px;
      .span1{
        width: 130px;
        text-align: right;
        margin-right: 10px;
        display: inline-block;
      }
      .span2{

      }
      b{
        font-size: 16px;
        color: $redColor;
      }
    }
    .p1:nth-last-child(1){
      margin-bottom: 0px;
    }
  }
  .amount-red {
  color: #e62129 !important;
}
.li {
        width: 100%;
        border: 1px solid #ddd;
        display: flex;
        align-items: center;
        padding: 10px;
        font-size: 15px;
        color: #000;
        margin-bottom: 15px;
        .cart-img,.image-slot{
          width: 80px;
          height: 80px;
        }
        .cart-img{
          padding: 0;
          img{
            width: 80px;
            height: 80px;
              object-fit: contain;
          }
        }
        .cart_div,.cart-img,.cart-main,.cart-sum {
          text-align: center;
          line-height: 20px;
        }
        .cart-main{
        }
        .cart-title{
          text-align: left;
        }
      }
      .marginB5{
        margin-bottom: 5px;
      }
      .address-container{
        textarea{
          width: 450px;
          height: 150px;
          border-radius: 5px;
          padding: 10px;
          border: 1px solid #ccc;
        }
      }
      .wordCount{
        margin-bottom: 30px;
        padding-bottom: 30px;
        border-bottom: 1px solid #ccc;
      }
}
</style>
