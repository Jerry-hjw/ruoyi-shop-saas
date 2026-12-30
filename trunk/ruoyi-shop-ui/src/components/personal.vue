<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="个人中心"
    >
      <template #right>
        <div class="chat">
          <img
            :src="chat"
            alt=""
            @click="message"
          />
        </div>
      </template>
    </van-nav-bar>
    <div class="wrapper">
      <div class="personal-header">
        <div class="bg-extend"></div>
        <div class="personal-card">
          <div class="flexContainer flexBewteen personal-list" @click="go('personalInformation')">
            <div class="personal-head">
              <van-image
                :src="headIcon"
                round
                :error-icon="defaultIcon"
                alt=""
              />
            </div>
            <div class="flexAuto">
              <div class="personal-name">{{ memberProfile.username }}</div>
              <div class="personal-number">{{ memberProfile.phone }}</div>
            </div>
            <div class="personal-head-right" >
              <img
                src="../assets/icon/icon_right.png"
                alt=""
              >
            </div>
          </div>
          <div class="flexContainer flexCenter personal-features">
            <div @click="go('/integral')">
              <div class="features-value">{{ memberProfile.integration }}</div>
              <div class="features-title" >积分</div>
            </div>
            <div @click="go('/collection')">
              <div class="features-value">{{ memberProfile.collection_number }}</div>
              <div class="features-title">收藏</div>
            </div>
            <div @click="go('/coupon')">
              <div class="features-value">{{ memberProfile.coupon_number }}</div>
              <div class="features-title">优惠券</div>
            </div>
          </div>
        </div>
      </div>
      <div class="order-container">
        <div class="order-head flexContainer flexBetween" @click="go('/order')">
          <div class="order-head-title">我的订单</div>
          <div class="order-head-more">查看全部 ></div>
        </div>
        <div class="order-features flexContainer flexBetween">
          <div class="order-features-list" @click="go('/order?type=1')">
            <div class="order-features-icon">
              <img
                src="../assets/icon/order_payment.png"
                alt=""
              ><span>{{orderStatusObj.pending}}</span>
            </div>
            <div class="order-features-name">{{orderStatusName1}}</div>
          </div>
          <div class="order-features-list" @click="go('/order?type=2')">
            <div class="order-features-icon">
              <img
                src="../assets/icon/order_ship.png"
                alt=""
              ><span>{{orderStatusObj.paymented}}</span>
            </div>
            <div class="order-features-name">{{orderStatusName2}}</div>
          </div>
          <div class="order-features-list" @click="go('/order?type=3')">
            <div class="order-features-icon">
              <img
                src="../assets/icon/order_receipt.png"
                alt=""
              ><span>{{orderStatusObj.shipped}}</span>
            </div>
            <div class="order-features-name">{{orderStatusName3}}</div>
          </div>
          <div class="order-features-list" @click="go('/refundList')">
            <div class="order-features-icon">
              <img
                src="../assets/icon/order_refund.png"
                alt=""
              ><span>{{orderStatusObj.refundTotal}}</span>
            </div>
            <div class="order-features-name">{{orderStatusName4}}</div>
          </div>
        </div>

        <!-- 订单物流状态 -->
        <div class="order-status"  v-if="showOrderAddress && slideAdressList.length > 0">
          <div class="prev-control" @click="handleChangeToPrev">  <van-icon name="arrow-left" /> </div>
          
          <van-swipe  :show-indicators="false" initial-swipe="0" ref="swiper">
            <van-swipe-item v-for="(item,k) in slideAdressList" :key="k" >
              <div class="order-main" @click="toOrderDetail(item.id)" >
                <div class="left-cover">
                    <!-- <van-image
                      :src="newOrderObj.pic"
                      :error-icon="defaultImg"
                    /> -->
                    <van-image
                      :src="item.pic"
                      :error-icon="defaultImg"
                    />
                </div>
                <div class="status-content">
                    <div class="time-row">
                      <!-- <span>派送中</span><span>{{ newOrderObj.time | formatTime }}</span> -->
                      <span v-if="!item.name">等待揽收</span> 
                      <span v-else>已发货</span>
                      <span>{{ item.time | formatTime }}</span>
                    </div>
                    <div class="address-row" v-if="item.name != '其他' && item.address">
                      <!-- {{ newOrderObj.address }} -->
                      {{ item.address }}
                    </div>
                </div>
              </div>
            </van-swipe-item>
          </van-swipe>
          
          <div class="next-control" @click="handleChangeToNext"> <van-icon name="arrow" />  </div>
        </div>


      </div>

      <div class="personal-features-container">
        <van-cell
          title="佣金管理"
          is-link
          @click="goPage(memberProfile.audit_status, memberProfile.status, false, memberProfile.franchisee_status)"
          v-if="memberProfile.distributor_id != null || memberProfile.franchisee_id != null"
        />
        <van-cell
          title="分销管理"
          is-link
          @click="goPage(memberProfile.audit_status, memberProfile.status, true, null)"
          v-if="memberProfile.distributor_id != null"
        />
        <van-cell title="账户与安全" is-link to="accountsAndSecurity" />
        <van-cell
          title="成为分销商"
          is-link
          :to="{ name: 'distributor' }"
          v-if="memberProfile.distributor_id == null"
        />
        <van-cell
          title="设置"
          is-link
          to="setting"
        />
        <van-cell
          title="关于酒微仓"
          is-link
          @click="go('/termsOfContent')"
        />
      </div>
      <div class="setting-btn">
        <van-button
          type="danger"
          block
          @click="logout"
        >退出当前账户</van-button>
      </div>
    </div>
    <Tabbar/>


  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api";
  import {getMemberProfile} from "@/api/shop/personal"
  import {getOrderStatusNumByMember, orderFollow,getOrderList} from "@/api/shop/order"
  import tabbar from "@/layouts/tabbar"
  import chat from "@/assets/icon/chat.png"
  import {getVerificationCode} from "@/api/shop/verificationCode";
  import {Notify} from "vant";
  import {getOrderRefundTotal} from "@/api/shop/refund";
  import {getImgUrl} from "@/api/api"
  import defaultIcon from "@/assets/icon/icon_header.png";
  import { logout } from "@/api/shop/login"
  import {setCurrentUrl, getBase ,removeToken} from '@/utils/auth'

  export default {

    name: 'personal',

    mixins: [],

    components: {
      Tabbar: tabbar
    },

    props: {},

    beforeRouteLeave (to, from, next) {
      if (to.name === 'distributor') {
        to.meta.isUseCache = false;
      }
      next();
    },

    data() {
      return {
        defaultIcon: defaultIcon,
        memberProfile : {},
        chat: chat,
        orderStatusNumList:[],
        orderStatusObj:{
          pending:null,
          paymented:null,
          shipped:null,
          received:null,
          refundTotal: null
        },
        headIcon: defaultIcon,
        orderStatusName1:'待付款',
        orderStatusName2:'待发货',
        orderStatusName3:'待收货',
        orderStatusName4:'退货退款',

        newOrderObj: null,  //最新待收货订单
        defaultImg: null,
        showOrderAddress: false,
        orderListLen: null,
        orderAddressList: [],
        slideAdressList: [],
        index: 0,
      }
    },

    computed: {},

    watch: {},

    created() {
      this.initMemberProfile();
      this.initOrderStatusNum();
      this.initOrderStatusName();
      if(getPlatFormType() === 'CN') {
        this.getAllOrderList();
      }
      
    },

    mounted() {
    },

    destroyed() {
    },

    filters: {
      "formatTime": function(t) {
        var myDate = new Date(t);
        let m = myDate.getMonth() + 1 > 9 ? Number(myDate.getMonth() + 1) : '0' + Number(myDate.getMonth() + 1);
        let d = myDate.getDate() > 9 ? Number(myDate.getDate()) : '0' + Number(myDate.getDate());
        return `${m}-${d}`;
      }
    },

    methods: {
      // 点击切换获取不同订单最新物流
      // 上一单物流
      handleChangeToPrev() {
        var len = this.orderListLen;
        this.index = this.index == len - 1 ? 0 : this.index + 1;
        this.$refs.swiper.prev()
      },
      // 下一单物流
      handleChangeToNext() {
        var len = this.orderListLen;
        this.index = this.index == 0 ? len - 1 : this.index - 1;
        this.$refs.swiper.next()
      },

      //获取全部待发货订单物流
      getAllOrderList() {
        const paramsData = {
            "current_page": 1,
            "page_size": 100,
            "search_value": null,
            "status": 2
          };
        getOrderList(paramsData).then(res => {
          this.orderAddressList = res.body.get_order_list_models;
          this.orderListLen = res.body.total_count;
          this.getNewOrder()
        });
        
      },

      //获取发货订单的物流信息
      async getNewOrder() {
          //总待收货订单数
          let arr = this.orderAddressList;
          if(arr.length > 0) {
            for(var i = 0; i < arr.length; i++) {
              let newOrderObj = {}
              let { get_order_list_product_models } = arr[i]
              //当前订单物流商品图
              newOrderObj.pic = get_order_list_product_models[0].pic ? getImgUrl() + get_order_list_product_models[0].pic : null;
              //默认图
              this.defaultImg = process.env.VUE_APP_BASE_URL + "/static/img/noPicture.9b8a960.jpg"
              newOrderObj.id = arr[i].id
              let id = arr[i].id
              const re = await orderFollow({ id });
              let newArr = re.body.kuaidi_response_list;
              if(newArr.length > 0) {
                if(newArr[0].nu) {
                  let nu = newArr[0].nu
                  let index = nu.indexOf('：')
                  let last = nu.lastIndexOf('：')
                  let name = nu.substring(index + 1, last - 5) 
                  let number = nu.substring(last + 1)
                  newArr.push({ ...newArr[0], ...{ name, number } })
                }
              }
              // 什么也没有
              if(newArr.length === 0) {
                newOrderObj.time = arr[i].create_time
                newOrderObj.address = "商家正在拣货中"
              }
              // 填了单号，但无物流信息， 或者物流公司信息填写其他
              else if(newArr.length != 0 && !newArr[newArr.length - 1].data) {
                if(newArr[newArr.length - 1].name) {
                  newOrderObj.name = newArr[newArr.length - 1].name
                }else{
                  newOrderObj.name = null
                }
                newOrderObj.time = arr[i].create_time
                newOrderObj.address = null
              }
              // 什么都有
              else{
                let follow = JSON.parse(newArr[newArr.length - 1].data);
                newOrderObj.address = follow[0].context
                newOrderObj.time = follow[0].time
                newOrderObj.name = newArr[newArr.length - 1].name
              }
              this.slideAdressList.push(newOrderObj)
            }
          }

      },

      // 前往订单详情页面
      toOrderDetail(id){
        this.$router.push('orderDetail/'+id);
      },

      getCurrencyType(){
        return getCurrency();
      },

      message(){
        // _MEIQIA('showPanel');
        const kefu = this.$parent.$children.filter(v => v.$el.className == 'suspension_box')[0]
        if(kefu) {
          kefu.$data.show = true
        }
      },
      logout(){
        logout().then(response => {
          setCurrentUrl(getBase() + "#/index");
          removeToken()
          this.$router.push("login")
        });
      },
      goPage(auditStatus, status, isGoDistributeManagement, franchiseeStatus){
        console.log('goPage auditStatus', auditStatus)
        console.log('goPage status', status)
        console.log('goPage franchiseeStatus', franchiseeStatus)

        if (auditStatus == 0) {
          this.$router.push("/applyWait")
        } else if ((status === '0' && (franchiseeStatus === undefined || franchiseeStatus == null))
          || (status === undefined && franchiseeStatus === 0)
          || (status === '0' && franchiseeStatus === 0)) {
          this.$router.push("/disable")
        } else {
          if (isGoDistributeManagement) {
            this.$router.push("/distributeManagement")
          } else {
            this.$router.push("/commission")
          }
        }
      },
      initMemberProfile() {
        this.showOrderAddress = getPlatFormType() !== "CN" ? false : true
        const that = this;
        getMemberProfile().then(response => {
          that.memberProfile = response.data.body;
          // console.log("memberProfile",JSON.stringify(that.memberProfile))
          if (response.data.body.head_icon !== '' && response.data.body.head_icon != null) {
            that.headIcon = that.getImg(response.data.body.head_icon)
          }
          console.log(that.memberProfile)
        });
      },
      initOrderStatusNum() {
        const that = this;
        getOrderStatusNumByMember({}).then(response => {
          var orderStatusNumList = response.body.get_order_status_num_by_member_model_list;
          // console.log("orderStatusNumList:" + JSON.stringify(orderStatusNumList))
          for(var i=0;i<orderStatusNumList.length;i++){
            if(orderStatusNumList[i].num < 1){
              continue;
            }
            if(orderStatusNumList[i].status === 0){
              this.orderStatusObj.pending = orderStatusNumList[i].num;
            }
            if(orderStatusNumList[i].status === 1){
              this.orderStatusObj.paymented = orderStatusNumList[i].num;
            }
            if(orderStatusNumList[i].status === 2){
              this.orderStatusObj.shipped = orderStatusNumList[i].num;
            }
            // if(orderStatusNumList[i].status === 3){
            //   this.orderStatusObj.received = orderStatusNumList[i].num;
            // }
          }
        });
        getOrderRefundTotal({}).then(response => {
          const total = response.data.body.total;
          if (total && total > 0) {
            this.orderStatusObj.refundTotal = total;
          }
        });
      },
      initOrderStatusName(){
        if (getPlatFormType() !== "CN") {
          this.orderStatusName2 = '已存仓';
          this.orderStatusName3 = '待提货';
        }
      },
      back() {
        this.$router.back()
      },
      go(index) {
        this.$router.push(index)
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

  /deep/ .van-hairline--bottom::after {
    border-bottom-width: 0;
  }

  .header {
    background: @primary-color;
  }


  .bg-extend {
    background: @primary-color;
    width: 100%;
    height: 100px;
    border-bottom-right-radius: 20px;
    border-bottom-left-radius: 20px;
  }

  .personal-card {
    margin: -65px 15px 15px;
    background: #fff;
    border-radius: 10px;
    padding: 0 0 15px;

    .personal-list {
      align-items: center;
      margin-bottom: 15px;
      padding: 15px 15px 0;
    }

    .personal-head {
      width: 50px;
      height: 50px;
      margin-right: 10px;
      overflow: hidden;
      border-radius: 10px;
      position: relative;

      /deep/ .van-image {
        width: 100%;
        height: 100%;
        margin-right: 10px;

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

    .personal-name {
      font-size: 16px;
      font-weight: 700;
      color: #333;
    }

    .personal-number {
      color: #999999;
    }

    .personal-head-right img {
      width: 10px;
    }

    .personal-features {
      padding: 0 15px;

      & > div {
        width: 20%;
        margin: 0 5%;
        text-align: center;
        color: #333;
        line-height: 22px;
        cursor: pointer;

        .features-value {
          font-size: 18px;
          font-weight: 400;
        }
      }
    }
  }

  .order-container {
    margin: 0 15px 15px;
    border-radius: 10px;
    background: #fff;

    .order-head {
      border-bottom: 1px solid @divider-color;
      line-height: 40px;
      padding: 0 15px;

      .order-head-title {
        color: #333;
      }

      .order-head-more {
        color: #999999;
      }
    }

    .order-features {
      padding: 0 25px;

      .order-features-list {
        padding: 25px 0 15px;
        text-align: center;

        .order-features-icon {
          position: relative;

          & img {
            width: 30px;
            margin-bottom: 5px;
          }

          & span {
            position: absolute;
            top: -10px;
            right: -5px;
            display: inline-block;
            border-radius: 50%;
            line-height: 18px;
            color: #fff;
            background: #e62129;
            min-width: 18px;
            font-size: 12px;
            text-align: center;
          }
        }
      }
    }

    // 订单物流状态
    .order-status {
      padding: 10px 16px;
      display: flex;
      overflow: hidden;
      width: 100%;
      align-items: center;

      .prev-control {
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 10px;
        font-size: 16px;
        color: #969799;
      }

      /deep/ .van-swipe, /deep/ .van-swipe__track,/deep/ .van-swipe-item{
        width: 100%;
      }
      .order-main {
        width: 100%;
        display: flex;
        overflow: hidden;
        align-items: center;
          .left-cover {
          width: 50px;
          height: 50px;
          overflow: hidden;
          border-radius: 8px;

          .prev {
            margin-right: 10px;
          }
          .next {
            margin-left: 10px;
          }
          /deep/.van-image {
            width: 100%;
            height: 100%;
            .van-icon__image {
              width: 100%;
              height: 100%;
            }
          }
        }
        .status-content {
          margin-left: 10px;
          display: flex;
          flex: 1;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          font-size: 14px;
          .time-row {
            display: flex;
            width: 100%;
            align-items: center;
            justify-content: space-between;
            span:nth-child(2) {
              color: rgb(181,181,183);
            }
          }
          .address-row {
            width: 100%;
            color: rgb(181,181,183);
            overflow: hidden;
            text-align: left;
            display: -webkit-box;
            -webkit-line-clamp: 1;
            -webkit-box-orient: vertical;
            text-overflow: ellipsis;
          }
        }
      }

      .next-control {
        display: flex;
        align-items: center;
        justify-content: center;
        margin-left: 10px;
        font-size: 16px;
        color: #969799;
      }

    }
  
  }

  .personal-features-container {
    margin: 0 15px 15px;
    background: #fff;
    border-radius: 10px;
    overflow: hidden;

    .personal-features-list {
      border-bottom: 1px solid @divider-color;
      padding: 10px 15px;
      line-height: 25px;
      align-items: center;
      color: #333;
    }
  }

  .setting-btn {
    padding: 15px;
  }

  .features-right img {
    width: 10px;
    display: flex;
    align-items: center;
  }

</style>

