<template>
  <div class="index_main">

    <div>
      <el-carousel
        trigger="click"
        :height="bannerWidth"
        class="index_banner"
      >
        <el-carousel-item
          v-for="obj in homeAdvertisementList"
          :key="obj.id"
        >
          <el-image :src="obj.picture | getImg" @click="handleAdvertisement(obj)" fit="cover">
            <div slot="error" class="image-slot">
              <img src="~@/assets/icons/noPicture_home_banner.png" alt="" >
            </div>
          </el-image>
          <!-- <img :src='obj.picture | getImg' @click="handleAdvertisement(obj)"> -->
        </el-carousel-item>
      </el-carousel>
    </div>
    <div class="layout flexContainer flexCenter warehouse-container">
      <div class="flexContainer flexCenter warehouse-list" @click="goSearchWarehouse(1)"><img
          src="~@/assets/icons/warehouse1.png"
          alt=""
        >国内仓</div>
      <div class="flexContainer flexCenter warehouse-list" @click="goSearchWarehouse(2)"><img
          src="~@/assets/icons/warehouse2.png"
          alt=""
        >保税仓</div>
      <div class="flexContainer flexCenter warehouse-list" @click="goSearchWarehouse(3)"><img
          src="~@/assets/icons/warehouse3.png"
          alt=""
        >海外仓</div>
<!--      <div class="flexContainer flexCenter warehouse-list" @click="goSearchWarehouse(4)"><img-->
<!--          src="~@/assets/icons/warehouse4.png"-->
<!--          alt=""-->
<!--        >新加坡仓</div>-->
    </div>
    <template v-if="time && time != null">
      <div class="layout margin-b-20">
        <div class="seckill-more margin-b-10"><span @click="go('/snapUp')">限时购频道>></span></div>
        <div class="seckill-container">
          <div class="seckill-left">
            <div class="seckill-left-title">秒杀活动</div>

            <div class="seckill-left-icon">
              <img src="../assets/icons/time.png" />
            </div>
            <div class="seckill-left-title2">
              <template  v-if="seckillTimeObj.status == 0">
                活动未开始<br/>
                距离秒杀活动开始还剩
              </template>
              <template v-else-if="seckillTimeObj.status == 1">
                <template v-if="time >= 0">
                  本场距离结束还剩
                </template>
                <template v-else>
                  本场已结束
                </template>
              </template>
            </div>
            <div v-if="time>=0">
              <CountDown
                :time="time"
                @timeArrival="timeArrival"
              />
            </div>
          </div>
          <div class="seckill-right">
            <ShopListTypeOne
              :data="seckillProductList"
              :notBtn="seckillTimeObj.status==1 && time >= 0 ? false : true"
              :layoutList="4"
              :type="'seckill'"
            />
          </div>
        </div>

      </div>
    </template>
    <div class="layout activity-container" v-if="homeActivityList.length >0">
      <div class="activity-title">
        <div class="activity-name">
          精选活动
          <span @click="go('/allActivity')">查看更多></span>
        </div>
        <ul class="allActivity_ul" >
          <li v-for="item in homeActivityList" :key="item.id" @click="go('/activityDetails/' + item.id)">
            <el-image :src="item.logo | getImg" fit="cover">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
          </li>
        </ul>
        <!-- <div class="brand-right">换一批<i class="el-icon-refresh"></i></div> -->
      </div>
    </div>
    <div class="layout brand-container">
      <div class="brand-title">
        <div class="brand-name">推荐品牌</div>
        <!-- <div class="brand-right">换一批<i class="el-icon-refresh"></i></div> -->
      </div>
      <BrandList
        :data="brandList"
        :number="12"
      />
    </div>
    <div class="layout">
      <div class=" sesstion margin-b-20" v-for="(item,index) in homeClassList" :key="item.id">
        <div class="special-zone margin-b-10" :style="index==0||index ==1?'':'grid-template-columns: 1fr 4fr'">
          <div class="special-zone-left">
            <div class="special-zone-title margin-b-15">{{item.name}}</div>
            <div class="special-zone-banner">
              <el-image :src="item.pc_icon | getImg" fit="cover">
                <div slot="error" class="image-slot">
                  <img src="~@/assets/icons/noPicture.png" alt="" >
                </div>
              </el-image>
            </div>
          </div>
          <div class="special-zone-center">
            <div class="special-zone-title margin-b-15"><span @click="go('/search?id='+item.id)">查看全部>></span></div>
            <div>
              <ShopListTypeOne
                :data="item.product_model_list"
                :layoutList="index==0 || index ==1?3:4"
              />
            </div>
          </div>
          <div class="special-zone-right" v-if="index == 0|| index ==1">
            <template v-if="index == 0">
              <div class="special-zone-title margin-b-15">热销排行榜</div>
              <div class="special-zone-right-div">
                <!-- {{seckillTimeObj}} -->
                <ShopListTypeTwo
                  :data="homeHotSaleList"
                />
              </div>
            </template>
            <template v-else-if="index == 1">
              <div class="special-zone-title margin-b-15">最新热卖</div>
              <div class="special-zone-right-div">
                <ShopListTypeTwo
                  :data="newHotProductList"
                />
              </div>
            </template>

          </div>
        </div>
        <!-- <BrandList
          :data="data"
          :number="6"
          size="small"
        /> -->
        <template v-if="index==0">
          <div class="advertisement-banner" v-for="item of categoryAdOne">
            <el-image :src="item.picture | getImg" @click="handleAdvertisement(item)" fit="cover">
              <div slot="error" class="image-slot" >
                <img src="~@/assets/icons/noPicture_banner.png" alt="" >
              </div>
            </el-image>
          </div>
        </template>
        <template v-if="index==1">
          <div class="advertisement-banner" v-for="item of categoryAdTwo">
            <el-image :src="item.picture | getImg" @click="handleAdvertisement(item)" fit="cover">
              <div slot="error" class="image-slot" >
                <img src="~@/assets/icons/noPicture_banner.png" alt="" >
              </div>
            </el-image>
          </div>
        </template>

      </div>
      <!-- <div class="advertisement-banner" v-for="(item,index) in categoryAd" v-if="index+1 > homeClassList.length">
        <el-image :src="item.picture | getImg" @click="handleAdvertisement(item)" fit="cover">
          <div slot="error" class="image-slot" >
            <img src="~@/assets/icons/noPicture_banner.png" alt="" >
          </div>
        </el-image>
      </div> -->
    </div>

    <!-- <div class="layout sesstion margin-b-20">
      <div class="special-zone margin-b-10">
        <div class="special-zone-left">
          <div class="special-zone-title margin-b-15">红酒专区</div>
          <div class="special-zone-banner">
            <img
              src="../assets/demo/brand_left.png"
              alt=""
            >
          </div>
        </div>
        <div class="special-zone-center">
          <div class="special-zone-title margin-b-15"><span>查看全部>></span></div>
          <div>
            <ShopListTypeOne
              :data="[]"
              :layoutList="3"
            />
          </div>
        </div>
        <div class="special-zone-right">
          <div class="special-zone-title margin-b-15">最新热卖</div>
          <div>
            <ShopListTypeTwo
              :data="[]"
            />
          </div>
        </div>
      </div>

      <div class="advertisement-banner">
        <img
          src="../assets/demo/banner2.png"
          alt=""
        >
      </div>
    </div> -->

    <div class="layout advertisement-container">
      <div class="brand-title">
        <div class="brand-name">为您推荐</div>
      </div>
      <ShopListTypeOne
        :data="homeRecommendProduct"
        :layoutList="5"
      />
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page.sync="homeRecommendProductPage.currentPage"
        :page-size="homeRecommendProductPage.pageSize"
        :total="homeRecommendProductPage.total"
        @current-change="getRecommendList"
        v-show="homeRecommendProductPage.total > homeRecommendProductPage.pageSize"
        >
      </el-pagination>
    </div>
    <Notice />

  </div>

</template>

<script>

import {getAdList, getPcAdList, getActivityList, getRecommendList, getNewProductList} from "@/api/shop/index"
import {getProductCategory} from "@/api/shop/classification"
import {getSeckillProductList} from "@/api/shop/seckill"
import {getBrandList} from "@/api/shop/brand"
import {getCateProductByHome} from "@/api/shop/search"
import {getSearchProductList} from "@/api/shop/searchProduct"

import { mapState, mapActions, store } from "vuex";
import {getDomesticUrl, getOverseasUrl, getSingaporeUrl} from "@/api/api"

import ShopListTypeOne from "@/components/shopListTypeOne";
import ShopListTypeTwo from "@/components/shopListTypeTwo";
import CountDown from "@/components/countDown";
import BrandList from "@/components/brandList";
import Notice from "@/components/notice";

export default {
  name: 'home',
  components: {
    ShopListTypeOne,
    BrandList,
    ShopListTypeTwo,
    CountDown,
    Notice
  },
  data() {
    return {
      loading: false,
      dataEmpty: false,
      data: [{},{},{},{}],
      homeAdvertisementList: [],
      time: null,
      seckillTimeObj:{},
      seckillProductList:[],
      homeHotSaleList:[],
      homeRecommendProduct:[],
      homeRecommendProductPage:{
        currentPage: 1,
        pageSize:15,
        total:0
      },
      brandList:[],
      homeClassList:[],
      bannerWidth:((document.body.scrollWidth)*0.2395)+'px',
      newHotProductList:[],
      categoryAd:[],
      categoryAdOne:[],
      categoryAdTwo:[],
      homeActivityList:[]
    }
  },
  created() {

  },
  mounted () {
    this.init();
    window.onresize= () => {
      return (() => {
        this.bannerWidth = ((document.body.scrollWidth)*0.2395)+'px'
      })();
    }
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    timeArrival() {
      // console.log("倒计时结束")
      setTimeout(() => {
        this.getSeckillProductList()
      }, 1000);
      setTimeout(() => {
        this.getSeckillProductList()
      }, 61*1000);

    },
    async init(){
      this.getAdList();
      this.getActivityList();
      this.getSeckillProductList()
      this.getNewProductList()
      this.getRecommendList()
      this.getBrandList()
      this.getCateProductByHome()
      this.getNewHotProductList()
      this.categoryAd = []
      await this.getCategoryAdOne()
      await this.getCategoryAdTwo()
    },
    async getCategoryAdOne(){
      this.loadingOpen();
      const params = {
        position: '2',
      };
      var response = await getPcAdList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        // this.categoryAd = [...this.categoryAd,...response.body.ad_list];
        this.categoryAdOne = response.body.ad_list;
      }
    },
    async getCategoryAdTwo(){
      this.loadingOpen();
      const params = {
        position: '3',
      };
      var response = await getPcAdList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        // this.categoryAd = [...this.categoryAd,...response.body.ad_list];
        this.categoryAdTwo = response.body.ad_list;
      }
    },
    async getAdList(){
      this.loadingOpen();
      const params = {
        position: '0',
      };
      var response = await getPcAdList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        // this.homeAdvertisementList = response.body.ad_list;
        this.homeAdvertisementList = response.body.ad_list.length>0?response.body.ad_list:[''];
      }
    },
    async getActivityList(){
      this.loadingOpen();
      const params = {
        current_page: 1,
        page_size: 4
      };
      var response = await getActivityList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.homeActivityList = response.body.get_activity_list;
      }
    },
    handleAdvertisement(o) {
      // o = {
      //   type: '0',
      //   type_content: 'http://www.baidu.com'
      // };
      if (o && o.type === '0') {
        let isInnerLink; // 是否內部鏈接標識
        let url = window.location.href
        let split = url.split('#')
        if(o.type_content.includes(split[0])){
          isInnerLink = true
        }
        if (isInnerLink === true) {
          const path = this.getCaption(o.type_content, '#'); // 截取第一個#號後面的字符串
          this.$router.push(path);
        } else {
          this.$router.push({path: '/externalLink', query: {link: o.type_content}});
        }
        // const options = this.$router.options;
        // if (o.type_content.search('http') !== -1) {
        //   for (const route of options.routes) {
        //     const routeName = route.name;
        //     if (routeName !== undefined) {
        //       if (o.type_content.search(routeName) !== -1 &&  // 有 routeName
        //         (o.type_content.search('.com') === -1 || o.type_content.search('.cn') === -1)) {  // 沒 .com / .cn
        //         isInnerLink = true;
        //         break;
        //       }
        //     }
        //   }
        //   if (isInnerLink === true) {
        //     const path = this.getCaption(o.type_content, '#'); // 截取第一個#號後面的字符串
        //     this.$router.push(path);
        //   } else {
        //     this.$router.push({path: '/externalLink', query: {link: o.type_content}});
        //   }
        // }
      } else if (o && o.type === '1') {
        this.$router.push({path: '/brand/' + o.type_content});
      } else if (o && o.type === '2') {
        this.go('/search?id='+o.type_content)
        // this.toCategory(Number(o.type_content));
      }
    },
    toCategory(id) {
      getProductCategory(id).then(response => {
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
    async getSeckillProductList() {
      const params = {
        "current_page": 1,
        "page_size": 5
      };
      this.loadingOpen();
      var response = await getSeckillProductList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.seckillTimeObj = response.body;
        this.seckillProductList = response.body.list;
        this.time = response.body.time;
      }
    },
    async getNewProductList() {
      const params = {
        current_page: 1,
        page_size: 999
      };
      this.loadingOpen();
      var response = await getNewProductList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.homeHotSaleList = response.body.get_new_product_list;
      }
    },
    async getNewHotProductList() {
      const params = {
        current_page: 1,
        page_size: 5,
        sort_by_sales_desc: true
      };
      this.loadingOpen();
      var response = await getSearchProductList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.newHotProductList = response.body.product_model_list;
      }
    },
    async getRecommendList() {
      const params = {
        current_page: this.homeRecommendProductPage.currentPage,
        page_size: this.homeRecommendProductPage.pageSize
      };
      this.loadingOpen();
      var response = await getRecommendList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.homeRecommendProduct = response.body.get_recommend_list;
        this.homeRecommendProductPage.total = response.body.total
      }
    },
    async getCateProductByHome() {
      const params = {};
      this.loadingOpen();
      var response = await getCateProductByHome(params)
      this.loadingStop();
      if (response.head.code == '00') {
        // var homeClassList = [{},{}]
        // response.body.get_cate_product_by_home_model_list = []
        // for(let i in response.body.get_cate_product_by_home_model_list){
        //   homeClassList[i] = response.body.get_cate_product_by_home_model_list[i]
        // }

        // this.homeClassList = homeClassList;
        this.homeClassList = response.body.get_cate_product_by_home_model_list;
      }
    },
    async getBrandList() {
      const params = {
        // brand_name: this.searchValue,
        // first_letter: this.letterSelect
      };
      this.loadingOpen();
      var response = await getBrandList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.brandList = response.body.get_brand_list;
      }
    },
    changePage(){

    },
    goSearchWarehouse(index){
      if(index == 1 || index == 2){
        window.location.href = getDomesticUrl()+"/#/search?warehouse="+index
      }else if(index === 4) {
        window.location.href = getSingaporeUrl()+"/#/warehouse?type="+index
      }else{
        window.location.href = getOverseasUrl()+"/#/warehouse?type="+index
      }
      // this.$router.push({name:'Search',params:{warehouse:index}});
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
.index_main{
  margin-top: -2px;
}
.el-carousel__item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.warehouse-container {
  padding: 20px 10px;
  font-size: 18px;
  color: #000;
  font-weight: 700;
  img {
    width: 30px;
    margin-right: 10px;
  }
}
.index_banner::v-deep{
  .el-image{
    width: 100%;
    height: 100%;
  }
  img{
    width: 100%;
    height: 100%;
  }
}
.warehouse-list {
  margin: 0 50px;
  cursor: pointer;
}
.brand-title {
  position: relative;
  padding: 10px 0;
}
.brand-name {
  font-size: 22px;
  font-weight: 600;
  text-align: center;
  margin-bottom: 10px;
}
.brand-container {
  margin-bottom: 20px;
}
.activity-container{
  margin-bottom: 20px;
  .activity-title{
    position: relative;
    padding: 10px 0;
  }
  .activity-name{
    font-size: 22px;
    font-weight: 600;
    text-align: center;
    margin-bottom: 10px;
    position: relative;
    span{
      font-weight: normal;
      font-size: 15px;
      color: #bbb;
      cursor: pointer;
      position: absolute;
      right: 0px;
      top: 5px;
    }
  }
  .allActivity_ul{
    display: flex;
    flex-wrap: wrap;
    li{
      width: calc(25% - 5px);
      margin: 0 2.5px;
      position: relative;
      height:0px;
      margin-bottom: 10px;
      padding-bottom: 15%;
      border-radius: 10px;
      overflow: hidden;
      cursor: pointer;
      border: 1px solid #ddd;
      background: #fff;
      .el-image{
        position: absolute;
        width: 100%;
        height: 100%;

        img{
          width: 100%;
          height: 100%;
        }
      }
      .image-slot{
        img{
          object-fit: contain;
        }
      }
      img{
        width: 100%;
        height: 100%;
        position: absolute;
        left: 0;
        top: 0;
      }
    }
  }
}
.brand-right {
  position: absolute;
  top: 13px;
  right: 0;
  font-size: 15px;
  color: #bbbbbb;
  cursor: pointer;
  i {
    margin-left: 5px;
    font-size: 20px;
    display: inline-block;
    vertical-align: middle;
    margin-top: -2px;
  }
}
.advertisement-container {
  margin-bottom: 80px;
}
.advertisement-banner {
  width: 100%;
  height: 130px;
  cursor: pointer;
  .el-image{
    width: 100%;
    height: 100%;
  }
  img {
    width: 100%;
    height: 130px;
    object-fit: cover;
  }
}
.special-zone {
  display: grid;
  grid-template-columns: 1fr 3fr 1fr;
  grid-column-gap: 10px;
}

.special-zone-banner::v-deep {
  width: 100%;
  height: calc(100% - 40px);
  .el-image{
    width: 100%;
    height: 100%;
    .image-slot{
      height: 100%;
      img{
        object-fit: contain
      }
    }
  }
  img {
    width: 100%;
    height: 100%;
    // object-fit: cover;
  }
}
.special-zone-title {
  height: 20px;
  line-height: 20px;
}
.special-zone-left {
  .special-zone-title {
    font-size: 22px;
    font-weight: 700;
    color: #000;
  }
}
.special-zone-center {
  .special-zone-title {
    font-size: 15px;
    text-align: right;
    color: #bbb;
    span {
      cursor: pointer;
    }
  }
}
.special-zone-right {
  /* 滾動條 */
  ::-webkit-scrollbar {
    width: 7px;
    height: 7px;
    background-color: #fff;
  }

  /*定义滚动条轨道 内阴影+圆角*/
  ::-webkit-scrollbar-track {
    border-radius: 10px;
    background-color: transparent;
  }

  /*定义滑块 内阴影+圆角*/
  ::-webkit-scrollbar-thumb {
    border-radius: 10px;
    background-color:#f7575e;
  }
  .special-zone-title {
    font-size: 15px;
    font-weight:bold;
    color: #000;
  }
  .special-zone-right-div{
    max-height: 645px;
    overflow: auto;
  }

}

.seckill-more {
  font-size: 15px;
  text-align: right;
  color: #bbb;
  span {
    cursor: pointer;
  }
}
.seckill-container {
  display: flex;
  justify-content: flex-start;
  align-items: stretch;
}
.seckill-left {
  width: 165px;
  margin-right: 10px;
  background: #f7575e;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-direction: column;
  min-height: 300px;
}
.seckill-right {
  flex: 1;
}
.seckill-left-title {
  text-align: center;
  color: #fff;
  font-size: 20px;
  line-height: 30px;
  font-weight: 600;
}
.seckill-left-title2 {
  text-align: center;
  color: #fff;
  font-size: 14px;
  line-height: 30px;
}

</style>
