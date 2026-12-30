<template>
  <div class="coupon">
<!--    <van-empty v-if="couponList.length<=0" description="暂无数据" />-->
    <ul class="coupon_ul">
      <van-list
        finished-text="没有更多了"
      >
        <li v-for="(obj,index) in couponList" class="li">
          <template v-if="obj.type == 1">
            <div class="coupon_main">
              <div class="coupon_left">
                <h1 class="h1">
                  <b>{{getCurrencyType()}}</b> {{obj.amount}}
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
                    <van-button v-if="obj.flag === 1">已领取</van-button>
                    <van-button v-else @click="receiveCoupon(obj,index,$event)">立即领取</van-button>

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
                    <van-button v-if="obj.flag === 1">已领取</van-button>
                    <van-button v-else @click="receiveCoupon(obj,index,$event)">立即领取</van-button>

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
                    <van-button v-if="obj.flag === 1">已领取</van-button>
                    <van-button v-else @click="receiveCoupon(obj,index,$event)">立即领取</van-button>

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
      </van-list>
    </ul>
  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api"
import {getCouponList,receiveCoupon} from "@/api/shop/coupon"
import {Notify} from "vant";

  const couponTypeEnum = [
    {
      type : -1,
      name: '运费券'
    },
    {
      type : 0,
      name: '通用券'
    },
    {
      type : 1,
      name: '限类券'
    },
    {
      type : 2,
      name: '限品券'
    }
  ];

  export default {
    name: 'CouponList',
    props: {
      useStatus: Number,
      couponList:Array
    },
    mixins: [],
    components: {
    },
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
        for (const o of couponTypeEnum) {
          if (o.type === type) {
            return o.name;
          }
        }
      }
    },

    watch: {
    },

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
          // alert(this.queryParams.currentPage);
          const params = {
            'use_status': this.useStatus,
            'current_page': this.queryParams.currentPage,
            'page_size': this.queryParams.pageSize,
          };
          getCouponList(params).then(response => {
            console.log('getcouponList response', response);
            const list = response.data.body.get_coupon_model_list;
            const total = response.data.body.total;

            // alert(total)

            for (let i = 0; i < list.length; i++) {
              this.couponPullRefresh.totalList.push(list[i]);
              const showObj = {
                id: list[i].id,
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
        let couponClass = 'li';
        // overdue used
        // 使用状态：0->未使用；1->已使用；2->已过期
        if (this.useStatus === 1) {
          couponClass += ' used';
        } else if (this.useStatus === 2) {
          couponClass += ' overdue';
        } else {
          if (couponType === -1) { // 邮费券
            couponClass += ' postage';
          }
        }
        return couponClass;
      },
      getAmountMessage(type, minPoint, discountType) {
        // discountType 优惠类型：0->固定面值满减；1->满件
        if (type === -1) {
          return '部分特殊商品运费除外'
        } else {
          const discountTypeMessage = discountType === 0 ? this.getShopCurrencyName() : '件';
          return '满' + minPoint + discountTypeMessage +  '可用';
        }
      },
      go(page) {
        this.$router.push(page);
      },
      receiveCoupon(obj,index,e){
        receiveCoupon({id:obj.id}).then(response => {
          console.log('receiveCoupon response', response);
          if(response.head.code == "00"){
            Notify({type: 'warning', message: '领取成功'});
            this.couponList[index].flag = 1;
            e.target.innerText = "已领取"
          }else{
            Notify({type: 'warning', message: response.head.message});
          }
        });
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
  .coupon_ul{
    padding: 15px;
    padding-top: 50px;
    .li{
      background: #fff;
      margin-bottom: 10px;;
      border: 1px solid #f0f0f0;
      .coupon_main{
        display: flex;
        justify-content: space-between;
        .coupon_left{
          position: relative;
          width: 120px;
          display: flex;
          flex-flow: column;
          text-align: center;
          justify-content: center;
          align-content: center;
          color: #fff;
          background: @red-color;
        }
        .coupon_left:after{
          content: " ";
          position: absolute;
          width: 4px;
          height: 100%;
          background-size: 100% auto;
          background-image: url('~@/assets/icon/coupon_bg.png');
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
          
          @media screen and (max-width: 768px) {
            font-size: 20px
          }
          @media screen and (max-width: 576px) {
            font-size: 18px;
          }
        }
        .p1{
          font-size: 12px;
          margin: 0 auto;
          width: 80%;
        }
        .p2{
          font-size: 16px;
          color: #333;
          padding-bottom: 10px;
          .span{
            background: @red-color;
            color: #fff;
            font-size: 12px;
            border-radius: 15px;
            padding: 2px 10px;
            display: inline-block;
          }
        }
        .time{
          text-align: right;
          color: #999;
          font-size: 13px;
          padding: 0 5px;
          .van-button{
            color: @red-color;
            border:1px solid @red-color;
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
          background: url('~@/assets/icon/icon_used.png');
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
    .li.overdue{
      .coupon_main{
        .coupon_left{
          background-image:none;
          background-color:#bababa;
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
  }

</style>

