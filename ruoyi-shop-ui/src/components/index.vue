<template>
  <div class="allContainerButton">
    <div class="index_header">
      <div class="index_header_top">
        <div class="index_search" @click="go('/search')"></div>
        <div class="index_logo">
          <img src="@/assets/icon/logo20220424001.png" alt="">
        </div>
        <div class="index_message" @click="message"></div>
      </div>
      <div class="index_header_banner">
        <div class="index_header_banner_bg"></div>
        <van-swipe class="my-swipe" :autoplay="3000" indicator-color="white">
          <van-swipe-item
            v-for="(obj, index) in homeAdvertisementList"
            :key=obj.id
          >
            <img :src=getImg(obj.picture) alt="" @click="handleAdvertisement(obj)">
          </van-swipe-item>
        </van-swipe>
      </div>
    </div>

    <div class="index_main">
      <div class="index_table">
        <ul>
          <li @click="goWarehouseUrl(1)">
            <img src="@/assets/icon/icon_index_1.png" alt="">
            国内仓
          </li>
          <li @click="goWarehouseUrl(2)">
            <img src="@/assets/icon/icon_index_2.png" alt="">
            保税仓
          </li>
          <li @click="goWarehouseUrl(3)">
            <img src="@/assets/icon/icon_index_3.png" alt="">
            海外仓
          </li>
<!--          <li @click="goWarehouseUrl(4)">-->
<!--            <img src="@/assets/icon/icon_index_4.png" alt="">-->
<!--            新加坡仓-->
<!--          </li>-->
        </ul>
      </div>
      <template v-if="time && time != null">
        <h1 class="h1" @click="go('/snapUp')">
        <span class="span1">
          秒杀活动
        </span>
          <span class="span1" v-if="seckillTimeObj.status == 0">
          未开始
        </span>
          <div>
            <van-count-down :time="time" class="clock">
              <template #default="timeData">
                <i class="i_clock"></i>
                <span class="block">{{ timeData.hours }}</span>
                <span class="colon">:</span>
                <span class="block">{{ timeData.minutes }}</span>
                <span class="colon">:</span>
                <span class="block">{{ timeData.seconds }}</span>
              </template>
            </van-count-down>
          </div>
        </h1>
        <SeckillHomeShopList
          :seckillTimeObj="seckillTimeObj"
          :shopList="seckillProductList"
        ></SeckillHomeShopList>
      </template>
      <template v-if="homeActivityList && homeActivityList.length > 0">
        <h1 class="h1">
        <span class="span1">
          精选活动
        </span>
          <div class="right">
            <span @click="go('/allActivity')">查看更多</span>
          </div>
        </h1>
        <div class="shopList_img">
          <ul>
            <li
              v-for="(obj, index) in homeActivityList"
              :key="obj.id"
              @click="go('/activityDetails/' + obj.id)"
            >
              <img :src="getImg(obj.logo)" alt="">
            </li>
          </ul>
        </div>
      </template>

      <h1 class="h1">
        <span class="span1">
          热销排行榜
        </span>
        <div class="right" @click="toHotSaleRank">
          <span>查看更多</span>
        </div>
      </h1>
      <ShopListTypeOne :shopList="homeHotSaleList"/>

      <h1 class="h2">
        <span class="span1">
          为您推荐
        </span>
      </h1>
      <ul>
        <van-pull-refresh  @refresh="onRefresh" v-model="homeRecommendProductPullRefresh.loading">
          <van-list
            v-model="homeRecommendProductPullRefresh.loading"
            :finished="homeRecommendProductPullRefresh.finished"
            finished-text="没有更多了"
            @load="onLoadRecommendProductList"
          >
            <ShopListTypeTwoIndex :shop-list="homeRecommendProductPullRefresh.totalList"/>
          </van-list>
        </van-pull-refresh>
      </ul>

    </div>
    <!-- <CustomerService /> -->
    <Tabbar/>
    <van-dialog v-model="notice" class="notice" show-confirm-button theme="round-button" confirmButtonColor='#f7575e'	@confirm="confirmNotice">
      <div class="text">
        <h1 class="alert_h1">酒微仓商城公告</h1>
        <p class="alert_p1">尊敬的顾客：</p>
        <p class="alert_p2">感谢您一直以来对酒微仓的关注和支持。为了进一步提升酒微仓商城购物服务体验，酒微仓商城进行了全面的改版升级，在新版商城试运行期间，可能会对您的访问造成影响，由此给大家带来的不便，敬请谅解！</p>
        <p class="alert_p3">酒微仓数字化科技网络有限公司</p>
        <p class="alert_p3">酒微仓（珠海）网络科技有限公司</p>
        <!--<p class="alert_p3">香港老酒林贸易有限公司</p>-->
        <p class="alert_p3">2021年7月14日</p>
      </div>
    </van-dialog>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getImgUrl,getDomesticUrl,getOverseasUrl,getSingaporeUrl} from "@/api/api"
import {getAdList, getActivityList, getRecommendList, getNewProductList} from "@/api/shop/index"
import {getSeckillProductList} from "@/api/shop/seckill"
import tabbar from "@/layouts/tabbar"
import SeckillHomeShopList from "@/layouts/seckillHomeShopList"
import ShopListTypeOne from "@/layouts/shopListTypeOne"
import ShopListTypeTwo from "@/layouts/shopListTypeTwo"
import ShopListTypeTwoIndex from "@/layouts/shopListTypeTwoIndex"
import CustomerService from "@/components/customerService"
import {getProductCategory} from "@/api/shop/classification"
import {getMemberInfo} from "@/api/shop/personal"
import {Dialog} from "vant";
import {getToken} from '@/utils/auth'

export default {

  name: 'index',

  mixins: [],

  components: {
    Tabbar: tabbar,
    ShopListTypeOne,
    ShopListTypeTwo,
    SeckillHomeShopList,
    ShopListTypeTwoIndex,
    CustomerService
  },

  props: {},

  data() {
    return {
      memberInfo:{},
      homeAdvertisementList: [],
      homeActivityList: [],
      homeHotSaleList: [],

      homeNewProductPullRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
        currentPage: 1,
        pageSize: 10,
      },
      homeRecommendProductPullRefresh: {
        list: [],
        totalList: [],
        loading: false,
        finished: false,
        refreshing: false,
        currentPage: 1,
        pageSize: 10,
        total: null,
      },

      // returnIcon: returnIcon,
      time: null,
      seckillProductList:[],
      seckillTimeObj:{},
      timer: new Date().getTime(),
      notice:false
    }
  },

  computed: {},

  watch: {},

  beforeRouteLeave (to, from, next) {
    if (to.name === 'warehouse') {
      to.meta.isUseCache = false;
    }
    if (from.name === 'index') {
      from.meta.isUseCache = false;
    }
    next();
  },

  activated() {
    // this.timer = new Date().getTime();
    // if (!this.$route.meta.isUseCache) {
    //   this.reset();
    //   this.initHomeAdvertisement();
    //   this.initActivityList();
    //   this.initHotSaleList();     // 初始化 热销排行榜（人气推荐）
    //   this.initSeckillProductList();
    // }
    // this.initMemberInfo();
  },

  created() {
    this.initHomeAdvertisement();
    this.initActivityList();
    this.initHotSaleList();     // 初始化 热销排行榜（人气推荐）
    this.initSeckillProductList();

    if(getToken()) { //有token 再发起请求
      this.initMemberInfo();
    }
    this.onRefresh();
  },

  mounted() {
    if(!localStorage.getItem('indexNotice1')){
      this.notice = true
    }
  },

  destroyed() {
  },

  methods: {
    getCurrencyType(){
      return getCurrency();
    },
    reset() {
      this.memberInfo = {};
      this.homeAdvertisementList = [];
      this.homeActivityList = [];
      this.homeHotSaleList = [];

      this.homeNewProductPullRefresh.list = [];
      this.homeNewProductPullRefresh.totalList = [];
      this.homeNewProductPullRefresh.loading = false;
      this.homeNewProductPullRefresh.finished = false;
      this.homeNewProductPullRefresh.refreshing = false;
      this.homeNewProductPullRefresh.currentPage = 1;
      this.homeNewProductPullRefresh.pageSize = 20;

      this.homeRecommendProductPullRefresh.list = [];
      this.homeRecommendProductPullRefresh.totalList = [];
      this.homeRecommendProductPullRefresh.loading = false;
      this.homeRecommendProductPullRefresh.finished = false;
      this.homeRecommendProductPullRefresh.refreshing = false;
      this.homeRecommendProductPullRefresh.currentPage = 1;
      this.homeRecommendProductPullRefresh.pageSize = 10;
      this.homeRecommendProductPullRefresh.pageSize = null;

      this.time = [];
      this.seckillProductList = [];
      this.seckillTimeObj = [];
      this.homeHotSaleList = [];

    },
    initMemberInfo(){
      getMemberInfo().then(response => {
        this.memberInfo = response.data.body;
        if (this.memberInfo.id && !this.memberInfo.password){
          Dialog.alert({
            message: '由于您是旧会员，请先重置密码',
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(()=>{
            this.$router.push({name: "changePassword"})
          })
        }
      })
    },
    onRefresh() {
      // 清空列表数据
      this.homeRecommendProductPullRefresh.finished = false;
      // 重新加载数据
      // 将 loading 设置为 true，表示处于加载状态
      this.homeRecommendProductPullRefresh.loading = true;
      this.homeRecommendProductPullRefresh.totalList = [];
      this.homeRecommendProductPullRefresh.currentPage = 1;
      this.onLoadRecommendProductList();
    },
    handleAdvertisement(o) {
      console.log('handleAdvertisement $router', this.$router);
      console.log('o', o);
      // const o = {
      //   type: '0',
      //   type_content: 'http://www.baidu.com'
      // };

      if (o && o.type === '0') {
        let isInnerLink; // 是否內部鏈接標識
        const options = this.$router.options;
        if (o.type_content.search('http') !== -1) {
          for (const route of options.routes) {
            const routeName = route.name;
            if (routeName !== undefined) {
              if (o.type_content.search(routeName) !== -1 &&  // 有 routeName
                (o.type_content.search('.com') === -1 || o.type_content.search('.cn') === -1)) {  // 沒 .com / .cn
                isInnerLink = true;
                console.log('該鏈接為內部鏈接');
                break;
              }
            }
          }
          if (isInnerLink === true) {
            const path = this.getCaption(o.type_content, '#'); // 截取第一個#號後面的字符串
            this.$router.push(path);
          } else {
            this.$router.push({name: 'externalLink', params: {link: o.type_content}});
          }
        }
      } else if (o && o.type === '1') {
        console.log('品牌分類~~~~~~~~~~~~~~~~');
        this.$router.push({path: '/brand/' + o.type_content});
      } else if (o && o.type === '2') {
        console.log('商品分類~~~~~~~~~~~~~~~~');
        this.toCategory(Number(o.type_content));
      }
    },
    toCategory(id) {
      getProductCategory(id).then(response => {
        console.log('getProductCategory', response);
        const name = response.data.body.name;
        this.$router.push({path: '/classifyDetail/' + name + '/' + id});
      });
    },
    getCaption(string, strIndex) {
      const arr = string.split(strIndex);
      let resultStr = '';
      for (let i = 0; i < arr.length; i++) {
        if (i !== 0) {
          resultStr += strIndex + arr[i];
        }
      }
      return resultStr.slice(1);
    },
    // 初始化 首页轮播图广告
    initHomeAdvertisement() {
      getAdList().then(response => {
        console.log("getAdList:", response);
        this.homeAdvertisementList = response.data.body.ad_list;
      });
    },
    // 初始化 首页精活活动
    initActivityList() {
      const paramsData = {
        "current_page": 1,
        "page_size": 4
      };
      getActivityList(paramsData).then(response => {
        this.homeActivityList = response.data.body.get_activity_list;
        console.log("homeActivityList:" +　JSON.stringify(this.homeActivityList));
      });
    },
    // 初始化 热销排行榜（人气推荐）
    initHotSaleList() {
      // getRecommendList(paramsData).then(response => {
      //   this.homeHotSaleList = response.data.body.get_recommend_list;
      // });
      const params = {
        "current_page": 1,
        "page_size": 3
      };
      getNewProductList(params).then(response => {
        this.homeHotSaleList = response.data.body.get_new_product_list;
      });
    },
    // 初始化 热销排行榜（人气推荐）
    initSeckillProductList() {
      const params = {
        "current_page": 1,
        "page_size": 6
      };
      getSeckillProductList(params).then(response => {
        this.seckillTimeObj = response.body;
        this.seckillProductList = response.body.list;
        this.time = response.body.time;
      });
    },
    // 初始化 为您推荐
    onLoadRecommendProductList() {
      setTimeout(() => {
        const paramsData = {
          "current_page": this.homeRecommendProductPullRefresh.currentPage,
          "page_size": this.homeRecommendProductPullRefresh.pageSize,
        };
        getRecommendList(paramsData).then(response => {
          const list = response.data.body.get_recommend_list;
          this.homeRecommendProductPullRefresh.total = response.data.body.total;
          for (let i = 0; i < list.length; i++) {
            this.homeRecommendProductPullRefresh.totalList.push(list[i]);
          }
          // 加载状态结束
          this.homeRecommendProductPullRefresh.loading = false;

          // 数据全部加载完成
          if (this.homeRecommendProductPullRefresh.total === this.homeRecommendProductPullRefresh.totalList.length) {
            this.homeRecommendProductPullRefresh.finished = true;
          } else {
            this.homeRecommendProductPullRefresh.currentPage += 1;
          }

        });

      }, 1000);
    },
    // 初始化 新品推荐
    // onLoadNewProductList() {
    //   setTimeout(() => {
    //     const paramsData = {
    //       "current_page": this.homeNewProductPullRefresh.currentPage,
    //       "page_size": this.homeNewProductPullRefresh.pageSize,
    //     };
    //     getNewProductList(paramsData).then(response => {
    //       const list = response.data.body.get_new_product_list;
    //       for (let i = 0; i < list.length; i++) {
    //         this.homeNewProductPullRefresh.totalList.push(list[i]);
    //       }
    //
    //       // 加载状态结束
    //       this.homeNewProductPullRefresh.loading = false;
    //
    //       // 数据全部加载完成
    //       if (list.length < this.homeNewProductPullRefresh.pageSize) {
    //         this.homeNewProductPullRefresh.finished = true;
    //       } else {
    //         this.homeNewProductPullRefresh.currentPage += 1;
    //       }
    //
    //     });
    //
    //   }, 1000);
    // },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    goWarehouseUrl(type){
      // this.go('/warehouse?type='+type)
      if(type === 3){
        window.location.href = getOverseasUrl()+"/#/warehouse?type="+type
      } else if(type === 4) {
        window.location.href = getSingaporeUrl()+"/#/warehouse?type="+type
      }else{
        window.location.href = getDomesticUrl()+"/#/warehouse?type="+type
      }
    },
    toHotSaleRank() {
      this.$router.push('/ranking');
    },
    message(){
      const kefu = this.$parent.$children.filter(v => v.$el.className == 'suspension_box')[0]
      if(kefu) {
        kefu.$data.show = true
      }
      // _MEIQIA('showPanel');
    },
    confirmNotice(){
      localStorage.setItem('indexNotice1', true);
      this.notice = false
    }
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");

.index_header {
  .index_header_top {
    background: @red-color;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 2px 0;
    height: 46px;
    position: relative;
    z-index: 9;
    .index_search {
      width: 20px;
      height: 20px;
      background-image: url('~@/assets/icon/icon_search2.png');
      background-size: contain;
      background-position: center center;
      margin-left: 15px;
    }

    .index_logo {
      text-align: center;

      img {
        height: 44px;
        margin-top: 15px;
      }
    }

    .index_message {
      width: 20px;
      height: 20px;
      background-image: url('~@/assets/icon/icon_message.png');
      background-size: contain;
      background-position: center center;
      margin-right: 15px;
    }
  }

  .index_header_banner {
    margin-bottom: 25px;
    position: relative;
    padding-bottom: 50%;
    height: 0px;
    .index_header_banner_bg {
      position: absolute;
      left: 0px;
      top: 0px;
      width: 100%;
      border-radius: 0 0 20px 20px;
      background: @red-color;
      height: 60%;
    }

    .my-swipe {
      position: absolute;
      width: calc(100% - 30px);
      height: 100%;
      left: 15px;
      top: 10px;
    }

    .my-swipe .van-swipe-item {
      color: #fff;
      font-size: 20px;
      line-height: 150px;
      text-align: center;
      background-color: @red-color;
    }

    .van-swipe-item {
      border-radius: 15px;
      overflow: hidden;

      img {
        width: 100%;
        height: 100%;
        display: block;
        object-fit: cover;
      }
    }
  }

}

.index_main {
  padding: 0 15px;

  .index_table {
    margin-bottom: 20px;

    ul {
      display: flex;
      justify-content: space-around;

      li {
        font-size: 15px;
        color: #000;
        background: #fff;
        border-radius: 15px;
        box-shadow: 0 0 5px #ddd;
        // flex: 1;
        flex: .3;
        text-align: center;
        margin: 0 2%;
        padding: 7px 0;
        cursor: pointer;
        img {
          width: auto;
          height: 20px;
          display: inline-block;
          vertical-align: middle;
          margin-right: 2px;
          margin-top: -3px;
        }
      }
    }
  }

  .h1, .h2 {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    margin-bottom: 10px;

    .span1 {
      font-size: 16px;
      color: #000;
      position: relative;
      padding: 0 5px;
    }

    .span1::after {
      content: " ";
      position: absolute;
      background-color: @red-color2;
      border-radius: 20px;
      width: 100%;
      height: 8px;
      bottom: 0;
      left: 0;
      z-index: -1;
    }

    .clock {
      display: flex;
      align-items: center;

      .i_clock {
        width: 18px;
        height: 18px;
        display: inline-block;
        background: url('~@/assets/icon/icon_clock2.png');
        background-size: contain;
        background-position: center center;
        margin-right: 5px;
      }

      .colon {
        display: inline-block;
        margin: 0 3px;
        color: #333;
      }

      .block {
        display: inline-block;
        width: 22px;
        color: #fff;
        font-size: 12px;
        text-align: center;
        background-color: @red-color;
        border-radius: 5px;
        font-weight: 400;
      }
    }

    .right {
      font-size: 14;
      font-weight: 400;
    }
  }

  .h2 {
    justify-content: center
  }


  .shopList_img {
    margin-bottom: 15px;

    ul {
      display: grid;
      grid-template-columns: 1fr 1fr;
      grid-row-gap: 10px;
      grid-column-gap: 10px;

      li {
        position: relative;
        height: 0px;
        padding-bottom: 60%;

        img {
          position: absolute;
          width: 100%;
          height: 100%;
          left: 0px;
          top: 0px;
          object-fit: cover;
          border-radius: 10px;
          background: url('~@/assets/icon/noPicture.jpg');
          background-size: cover;
          background-position: center;
        }
      }
    }

  }
}

.notice{
  background-image: url(~@/assets/icon/logo4.png);
  background-repeat: no-repeat;
  background-position: center center;
  background-size: 50% auto;
  .text{
    padding: 20px 20px 40px;
  }
  .alert_h1{
    color: #ff0000;
    margin-bottom: 10px;
    font-size: 16px;
    font-weight: bold;
    text-align: center;
  }
  .alert_p1{
    text-align: left;
    color: #333;
    font-size: 14px;
    margin-bottom: 5px;
  }
  .alert_p2{
    text-align: justify;
    color: #333;
    font-size: 14px;
    text-indent: 2em;
    margin-bottom: 10px;
    line-height: 20px;
  }
  .alert_p3{
    text-align: right;
    color: #333;
    font-size: 14px;
    margin-bottom: 2px;
  }
}

@media screen and (max-width: 500px) {
  .index_main {
    .index_table {
      ul {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 10px;
      }
    }
  }
}

</style>

