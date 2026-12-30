<template>
  <div class="productDetails">
    <div class="layout">
      <div class="productDetails_breadcrumb">
        酒类 > <span @click="go('/brand/'+productObj.brand_id)">{{productObj.brand_name}}</span> > <span class="span">{{productObj.name}}</span>
      </div>
      <div class="productDetails_info">
        <div class="imgList">
          <div class="bigImg">
            <el-image :src="bigPic" fit="contain">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
          </div>
          <div class="imgList_ul">
            <ul v-if="pics.length>1" style="">
              <li v-for="(item,index) in pics" :key="'p_'+index" @mouseover="updateBigPic(item)" :class="bigPic==item?'active':''">
                <el-image :src="item" :previewSrcList="pics">
                  <div slot="error" class="image-slot" fit="contain">
                    <img src="~@/assets/icons/noPicture.png" alt="" >
                  </div>
                </el-image>
              </li>
            </ul>
          </div>

        </div>
        <div class="right">
          <p class="p1">
            <el-image :src="productObj.brand_pic | getImg" fit="contain">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
            {{productObj.brand_name}}</p>
          <h1 class="h1">
            {{productObj.name}}
          </h1>
          <p class="p2">
            {{productObj.sub_title}}
          </p>
          <div class="RushToBuy" v-if="activityType">
            <div class="left">
              <i></i>
              <template v-if="activityType==2">限时抢购</template>
              <template v-if="activityType==1">精选活动</template>
            </div>
            <div class="right">
              <template v-if="time<=0">
                <span class="span">已结束</span>
              </template>
              <template v-else>
                <span class="span">距离结束</span>
                <CountDown
                  :time="time"
                  @timeArrival="timeArrival"
                />
              </template>
            </div>
          </div>
          <div class="price">
            <div class="price_left">
              <template v-if="activityType==0">
                <template v-if="productObj.franchisee_type != null && productObj.franchisee_type != -1">
                  加盟价
                </template>
                <template v-else>
                  会员价
                </template>
              </template>
              <template v-if="activityType==1">活动价</template>
              <template v-if="activityType==2">秒杀价</template>

              <span class="span" >
                {{getCurrency()}}
                <template v-if="selectList.length!=1">{{productObj.price}}</template>
                <template v-else>{{selectList && selectList[0].price}}</template>

              </span>
              <s v-if="productObj.original_price">
                <template v-if="activityType==2 || activityType == 1">零售价</template>
                <template v-else>
                  <template v-if="productObj.franchisee_type != -1 && productObj.franchisee_type != null">
                    会员价
                  </template>
                  <template v-else>
                    零售价
                  </template>
                </template>
                {{getCurrency()}}{{productObj.original_price}}
              </s>
            </div>
            <div class="price_right">
              销量：<template v-if="activityType">{{productObj.sales}}</template><template>{{productObj.sale}}</template>
            </div>
          </div>
          <!-- <p class="p3">
            <span class="span1">活动</span>
            买二送一
          </p> -->
          <p class="p3" v-if="couponDetail && couponDetail != null" >
            <span class="span1">领券</span>
            {{couponDetail}}
            <span class="span2" @click="updateCouponDrawer(true)">立即领券></span>
          </p>
          <template>
            <p class="p3" v-if="productObj.tax && productObj.tax != 0">
              <span class="span1">税费</span>
              预估￥{{productObj.tax}}，实际税费请以提交订单时为准   <span class="span2">税费收取规则</span>
            </p>
          </template>
          <p class="p3">
            <span class="span1">配送</span>
            <span class="span3" v-if="warehouseType==0">保税仓直邮</span>
            <span class="span3" v-if="warehouseType==1">国内仓直邮</span>
            <span class="span3" v-if="warehouseType==2">海外仓自提</span>
            <span class="span2" @click="distributionNotice">
              查看须知>
            </span>
            <!-- <div class="detail_distribution_notice" @click="distributionNotice">
              <img src="~@/assets/icon/icon_distribution_notice.gif" alt="" v-if="warehouseType==0 || warehouseType==2">
              查看须知
            </div> -->
          </p>
          <p class="p3" >
            <span class="span1">库存</span>
            剩余
            <template v-if="selectList.length!=1">{{sku.stock_num || sku.stock || 0}}</template>
            <template v-else>{{selectList && selectList[0].stock_num || selectList[0].stock || 0}}</template>
            {{productObj.unit}}
          </p>
          <!-- {{selectList}} -->
          <p class="p3" v-for="(item,index) in sku.tree" >
            <span class="span1">{{item.k}}</span>
            <ul class="specifications">
              <li v-for="(i,i_index) in item.v" @click="i.sku!= 0 && ifStock(index,i_index)" :class="[item.isSku ==i_index?'active':'',i.sku==0?'display':'']"> {{i.name}}</li>
            </ul>
          </p>
          <p class="p3">
            <span class="span1">数量</span>

            <template v-if="selectList.length!=1">
              <el-input-number size="mini" :min="1" :max="sku.stock_num || sku.stock || 0" v-model="num" ></el-input-number>
            </template>
            <template v-else>
              <el-input-number size="mini" :min="1" :max="selectList[0].stock_num || selectList[0].stock" v-model="num" ></el-input-number>
            </template>
          </p>
          <div class="btn">
            <template v-if="pullOffShelves">
              <el-button class="disabled" disabled>已下架</el-button>
            </template>
            <template v-else-if="time<=0">
              <el-button class="disabled" disabled>已结束</el-button>
            </template>
            <template v-else>
              <template v-if="productObj.status == 0">
                <el-button class="disabled" disabled>已下架</el-button>
              </template>
              <template v-else-if="sku.stock_num < 1">
                <el-button class="disabled" disabled>已售罄</el-button>
              </template>
              <template v-else>
                <el-button class="buy" @click="addCartItem(2)">立即购买</el-button>
                <el-button type="primary" class="cart" @click="addCartItem(1)">加入购物车</el-button>
              </template>
            </template>
            <el-popconfirm
              title="确定取消收藏吗？"
              @confirm="clickFollow"
              v-if="followed == true"
            >
              <div class="collection" slot="reference">
                <i class="i_collection active"></i>取消收藏
              </div>
            </el-popconfirm>
            <div @click="clickFollow" class="collection" v-else>
              <i class="i_collection" ></i>收藏
            </div>

          </div>
        </div>
      </div>
      <div class="productDetails_detail">
        <div class="left">
          <div class="brand">
            <el-image :src="productObj.brand_pic | getImg" fit="contain">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
            <p class="p1">{{productObj.brand_name}}</p>
            <el-button type="primary" @click="go('/brand/'+productObj.brand_id)">品牌主页</el-button>
          </div>
          <div class="brand_list">
            <ShopListTypeOne
              :data="brandHotSaleProductList"
              :layoutList="1"
            />
          </div>
        </div>
        <div class="right">
          <div class="right_div">
            <div class="productDetails_detail_table">
              <span class="active">商品介绍</span>
              <span @click="goComments">商品评价({{comments.total_comments}})</span>
            </div>
            <div class="productDetails_detail_img">
              <div v-html='productObj.detail_html'></div>
            </div>
            <div class="productDetails_detail_comment" id="comments">
              <div class="title">
                <span class="span1">商品评价({{comments.total_comments}})</span>
                <span class="span2" v-if="comments.total_comments>commentsPage.pageSize && !commentsPage.showPage" @click="showMoreComments">查看全部</span>
              </div>
              <div class="title_tag">
                <ul>
                  <li>五星 ({{comments.five_star_comments}})</li>
                  <li>四星 ({{comments.four_star_comments}})</li>
                  <li>三星 ({{comments.three_star_comments}})</li>
                  <li>二星 ({{comments.two_star_comments}})</li>
                  <li>一星 ({{comments.one_star_comments}})</li>
                </ul>
              </div>
              <ul class="productDetails_detail_comment_ul">
                <li v-for="item in comments.get_comments_list_models" :key="item.id">
                  <div class="img">
                    <img src="~@/assets/icons/icon_header.png" alt="" v-if="item.icon == null">
                    <img :src="item.icon | getImg" alt="" v-else>
                  </div>
                  <div class="right">
                    <p class="p1">
                      <span class="span">{{item.member_name}}</span>

                      <i v-for="i in 5" :class="i<=item.comment_star?'active':''"></i>
                    </p>
                    <p class="p1">
                      {{item.comment_content}}
                    </p>
                  </div>
                </li>
              </ul>
              <el-pagination
                background
                layout="prev, pager, next"
                :current-page.sync="commentsPage.currentPage"
                :page-size="commentsPage.pageSize"
                :total="commentsPage.total"
                @current-change="changCommentPage"
                v-show="commentsPage.showPage"
                >
              </el-pagination>
            </div>
          </div>
          <RecommendList />
        </div>
      </div>


    </div>
    <CouponList
      :couponList="couponList"
      :couponDrawer="couponDrawer"
      @updateCouponDrawer="updateCouponDrawer"
      @updateCouponList="updateCouponList"
    />
  </div>
</template>

<script>
import {cancelCollect, addCollect, judgeProductCollection, getCollectionTotal} from "@/api/shop/collection"
import { getRecommendList } from "@/api/shop/index"

import { getProductDetail,addCartItem,placeOrderBuyNow } from "@/api/shop/productDetails"
import { getComments } from "@/api/shop/comment"
import { getCouponByProductId } from "@/api/shop/coupon"
import { getSearchProductList } from "@/api/shop/searchProduct"
import { getSeckillProductDetail } from "@/api/shop/seckill"
import { getActivityProductDetail } from "@/api/shop/activity"
import { getImgUrl, getCurrency, getShopType } from "@/api/api"
import { mapState, mapActions, store } from "vuex";

import { getToken } from '@/utils/auth'
import ShopListTypeOne from "@/components/shopListTypeOne";
import RecommendList from "@/components/recommendList";
import CountDown from "@/components/countDown";
import CouponList from "@/components/couponList";

export default {
  name: 'productDetails',
  props: [],
  components: {
    ShopListTypeOne,
    CountDown,
    RecommendList,
    CouponList
  },
  computed: {
  },
  data() {
    return {
      num:1,
      productId : null,
      warehouseType : null,
      productObj : {},
      followed: {},
      comments:{
        get_comments_list_models:[]
      },
      commentsPage: {
        currentPage:1,
        pageSize:5,
        total:0,
        showPage:false
      },
      couponList:[],
      couponDetail:'',
      brandHotSaleProductList:[],
      pics:[],
      bigPic:null,
      sku: {
        tree:[],
        list:[],
        isSku:[],
        none_sku:true,
        collection_id:null,
        price:0,
        stock_num:0
      },
      selectList:[],
      activityType:0 , // 0：普通商品  1：活动商品  2：秒杀商品
      time: 60000,
      pullOffShelves:false,
      couponDrawer:false
    }
  },
  watch:{
    $route(to,from){
      this.getActivityType()
      this.init()
      // 根据路由判断是秒杀还是精选
    }
  },
  async mounted() {
    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    getCurrency(){
      return getCurrency()
    },
    async init(){
      this.productId = this.$route.params.id;
      this.warehouseType = this.$route.params.warehouseType;
      this.getActivityType()
      await this.getProductDetail();
      await this.setSku();
      // this.fristSelect()
      if(getToken()){
        this.initFollowed();
      }

      this.initComments()
      this.initCoupon()
      this.initBrandHotSaleProductList()
      this.fristSelect()
    },
    async getProductDetail(){
      this.loadingOpen();
      const params = {
        id:this.productId,
        warehouse_type:this.warehouseType
      };
      var response = null
      if(this.activityType == 0){
        response = await getProductDetail(params)
      }else if(this.activityType == 1){
        response = await getActivityProductDetail(params)
      }else if(this.activityType == 2){
        response = await getSeckillProductDetail(params)
      }

      this.loadingStop();
      if (response.head.code == '00') {
        this.productObj = response.body;
        this.productId = this.productObj.id;
        let reg = new RegExp('profile/','g')
        if(this.productObj.detail_html){
          this.productObj.detail_html = this.productObj.detail_html.replace(reg,getImgUrl()+'/profile/');
        }
        if(this.productObj.pic != null && this.productObj.pic){
          var pics = []
          if(this.productObj.pic.indexOf(",") != -1){
            pics = this.productObj.pic.split(",")
          }else{
            pics.push(this.productObj.pic)
          }
          for(let i in pics){
            pics[i] = getImgUrl()+pics[i]
          }
          setTimeout(() => {
            this.pics = pics
            this.bigPic = pics[0]
          }, 200);

        }
        // 倒计时处理
        if(this.activityType == 1){
          this.time = this.productObj.end_time - Date.now();
        }else if(this.activityType == 2){
          this.time = this.productObj.time;
        }

      }
    },
    setSku(){
      let sku = this.sku;
      let obj = this.productObj
      if(obj.spec_type === 1){
        var tree = [];
        let getSkuList = obj.get_product_detail_sku_model_list;
        var list = [];
        for(var i = 0;i<getSkuList.length;i++){
          var sl = {};
          sl.id = getSkuList[i].sku_id;
          sl.price = getSkuList[i].price;
          sl.stock_num = getSkuList[i].stock_num;
          sl.imgUrl = getImgUrl(getSkuList[i].pic);
          var spdata = JSON.parse(getSkuList[i].spdata);
          for(var j = 0;j<spdata.length;j++){
            sl[spdata[j].key] = spdata[j].value;
            this.setTree(tree,spdata[j]);
          }
          list.push(sl)
        }
        sku.tree = tree;
        sku.list = list;
      }else{
        sku.none_sku = true;
        sku.collection_id = obj.id;
      }
      sku.price = obj.price;
      sku.stock_num = obj.stock;

    },
    setTree(tree,spdata){
      var f = false;
      for(var i=0;i<tree.length;i++){
        if(tree[i].k === spdata.key){
          f = true;
          var ff = false;
          for(var j=0;j<tree[i].v.length;j++){
            if(tree[i].v[j].name === spdata.value){
              ff = true;
            }
          }
          if(!ff){
            tree[i].v.push({id:spdata.value,name:spdata.value})
          }

        }
      }
      if(!f){
        var tr = {k:spdata.key,k_s:spdata.key,v:[]}
        tree.push(tr)
        this.setTree(tree,spdata)
      }
    },
    async clickFollow() {
      this.loadingOpen();
      const params = {
        type: 0,
        warehouse_type: this.warehouseType,
        product_id: this.productId
      };
      if(this.activityType == 1){
        params.activity_product_id = this.$route.params.id;
      }else if(this.activityType == 2){
        params.seckill_product_id = this.$route.params.id;
      }
      params.type = this.activityType;
      if (this.followed) {
        const response = await cancelCollect(params)
        this.loadingStop();
        if (response.head.code == '00') {
          this.followed = false;
        }
      } else {
        const response = await addCollect(params)
        this.loadingStop();
        if (response.head.code == '00') {
          this.followed = true;
        }
      }
    },
    async initFollowed(){
      this.loadingOpen();
      const params = {
        type:0,
        product_id:this.productId,
        warehouse_type:this.warehouseType
      };
      if(this.activityType == 1){
        params.activity_product_id = this.$route.params.id;
      }else if(this.activityType == 2){
        params.seckill_product_id = this.$route.params.id;
      }
      params.type = this.activityType;
      var response = await judgeProductCollection(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.followed = response.body.collected;
      }
    },
    async initComments(){
      this.loadingOpen();
      const params = {
        product_id:this.productId,
        warehouse_type:this.warehouseType,
        current_page:this.commentsPage.currentPage,
        page_size:this.commentsPage.pageSize
      };
      var response = await getComments(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.comments = response.body;
        this.commentsPage.total = response.body.total_comments
      }
    },
    async initCoupon(){
      this.loadingOpen();
      const params = {
        product_id:this.productId,
      };
      var response = await getCouponByProductId(params)
      this.loadingStop();
      if (response.head.code == '00') {
        for(let i of response.body.coupon_by_product_detail_model_list){
          i.flag = i.flag || 0
        }
        this.couponList = response.body.coupon_by_product_detail_model_list;
        this.setCouponDetail();
      }
    },
    setCouponDetail(){
      if(this.couponList && this.couponList.length > 0){
        let list = this.couponList;
        var couponDetail = "";
        for(var i=0;i<list.length;i++){
          if(list[i].type == 0){
            if(list[i].discount_type == 0){
              couponDetail = couponDetail + " 满" + list[i].min_point + this.getShopCurrencyName() + "减" + list[i].amount + this.getShopCurrencyName();
            }else if(list[i].discount_type == 1){
              couponDetail = couponDetail + " 满" + list[i].min_point + "件" + list[i].amount + "折";
            }else{
              couponDetail = couponDetail + " 满" + list[i].min_point + this.getShopCurrencyName() + list[i].amount + "折";
            }
          }else if(list[i].type == 1){
            couponDetail = couponDetail + " " + list[i].amount + this.getShopCurrencyName() + "运费优惠券";
          }
        }
        this.couponDetail = couponDetail;
      }
    },
    getShopCurrencyName(){
      if (getShopType() === "HK") {
        return "HKD";
      } else {
        return "元"
      }
    },
    changCommentPage(){
      this.initComments()
    },
    showMoreComments(){
      this.commentsPage.showPage = true
    },
    goComments() {
      document.body.scrollTop = document.documentElement.scrollTop = document.getElementById('comments').offsetTop - 50
    },
    async initBrandHotSaleProductList(){
      this.loadingOpen();
      const params = {
        brand_id:[this.productObj.brand_id],
        current_page: 1,
        page_size: 5,
        sort_by_sales: true
      };
      var response = await getSearchProductList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.brandHotSaleProductList = response.body.product_model_list;
      }
    },
    updateBigPic(img){
      this.bigPic = img
    },
    ifStock(index,i_index){

      // 选中的商品高亮
      this.sku.tree[index].isSku = i_index;
      this.updateSku()
    },
    updateSku(){

      var selectSku = {}
      var sku0 ={}
      // 获取选中的商品规格和内容
      for(let i of this.sku.tree){
        sku0[i.k] = []
        if(i.isSku>=0){
          selectSku[i.k] = i.v[i.isSku].name
        }
      }
      var list = JSON.parse(JSON.stringify(this.sku.list))

      // 获取选中的商品
      var selectList = []
      for(let i in selectSku){
        if(selectList.length){
          var arr = []
          for(let item of selectList){
            if(item[i] == selectSku[i]){
              arr.push(item)
            }
          }
          selectList = arr
        }else{
          for(let item of list){
            if(item[i] == selectSku[i]){
              selectList.push(item)
            }
          }
        }

      }
      // 获取库存为0的列表
      var list = []
      for(let i in selectSku){
        for(let item of this.sku.list){
          if(item[i] == selectSku[i]){
            if(item.stock_num == 0){
              list.push(item)
            }
          }
        }
      }
      // 去掉重复记录
      list = [...new Set(list)]

      // 用json方式记录为0的规格 sku0{ aa:[],bb:[]}
      for(let i of list){
        for(let item in sku0){
          sku0[item].push(i[item])
        }
      }
      // 去掉重复记录
      for(let item in sku0){
        sku0[item] = [...new Set(sku0[item])]
      }

      // 去掉选中的规格
      this.sku.tree.forEach((item)=>{
        item.v.forEach((i,index)=>{
          if(index == item.isSku){
            var fIndex = sku0[item.k].findIndex(val => val === i.name) ;
            if(fIndex >= 0){
              sku0[item.k].splice(fIndex,1)
            }
          }
        })
      })

      // 界面渲染库存为0的按钮禁止
      this.sku.tree.forEach((item)=>{
        item.v.forEach((i,index)=>{
          if(sku0[item.k].includes(i.name)){
            i.sku = 0
          }else{
            delete i.sku
          }
        })
      })

      // 选中的记录
      if(selectList.length ==1 ){
        this.selectList = selectList
      }

    },
    fristSelect() {
      if(this.productObj.spec_type == 0){
        this.selectList[0] = this.productObj
      }else{
        for(let item of this.sku.tree){
          if(item.v.length == 1){
            item.isSku = 0
          }
        }
        this.updateSku()
      }

    },
    async addCartItem(index){
      if(!this.pullOffShelves){
        if(this.selectList.length==1){
          if(!getToken()){
            this.go('/login?returnUrl='+this.$route.path)
            return false;
          }
          if(this.selectList[0].stock_num == 0 || this.selectList[0].stock ==0 || this.stock_num == 0 || this.stock ==0){
            this.$notify({
              message: '库存不足',
              type: 'warning'
            });
            return false;
          }
          this.loadingOpen();
          const params = {
            product_id:this.productObj.id,
            activity_id: this.$route.params.id,
            warehouse_type: this.warehouseType,
            quantity:this.num,
            activity_type: this.activityType
          };
          /*if(this.activityType){
            params.activity_product_id = this.$route.params.id
            if(this.activityType == 1){
              params.activity_id = this.$route.params.id
            }
          }*/
          if(this.productObj.spec_type === 1){
            params.sku_id = this.selectList[0].id
          }
          var response;
          if(index == 1){
            response = await addCartItem(params)
            this.loadingStop();
            if(response.head.code == "00"){
              this.$notify({
                message: '已加入购物车',
                type: 'success'
              });
            }
          }else if(index == 2){
            response = await placeOrderBuyNow(params)
            this.loadingStop();
            if(response.head.code == "00"){
              this.$router.push("/placeOrder");
            }else{
              this.$notify({
                message: response.head.message,
                type: 'warning'
              });
            }
          }

        }else{
          this.$notify({
            message: '请选择商品',
            type: 'warning'
          });
        }
      }else{
        this.$notify({
          message: '商品已下架',
          type: 'warning'
        });
      }
    },
    getActivityType(){
      if(this.$route.name == 'ProductDetails'){
        this.activityType = 0
      }else if(this.$route.name == 'ProductDetailsActivity'){
        this.activityType = 1
      }else if(this.$route.name == 'ProductDetailsSeckill'){
        this.activityType = 2
      }
    },
    async timeArrival(){
      console.log("执行了这个")
      await this.getProductDetail()
      this.pullOffShelves = true
    },
    distributionNotice(){
      var html = ''
      if(this.warehouseType==0){
        html = `<p>1、根据海关政策：单笔交易限值为人民币5000元，个人年度交易额限值为人民币26000元；</p>
                <p>2、根据海关政策：购买人需要提供身份证号码、真实姓名等信息进行报关；</p>
                <p>3、限值以内的进口商品，跨境电商综合税17.89%（葡萄酒）、28.88%（烈酒）、9.1%（酒具用品）。</p>
                `
      }else if(this.warehouseType==1){
        html = `<p>1、由于商品的特殊性，在商品收货后不可申请退货退款。</p>`
      }else if(this.warehouseType==2){
        html = `<p>1、海外仓仅限澳门和香港门店自提或他人代提，请谨慎下单；</p>
                <p>2、提货时间：周一至周日11：00至22：00；</p>
                <p>3、提货地址：澳门黑沙环马揸度博士大马路31-55号海景豪园店铺C；</p>
                <p>4、订单付款成功后10天如未提取的订单货品，将自动转入存仓模式。仓储费按月计收；</p>
                <p>5、提货预约电话：+853 2843 6796 ，请提前预约提货。</p>`
      }
      this.$alert(html, '购买须知', {
        confirmButtonText: '确定',
        dangerouslyUseHTMLString: true,
        callback: action => {
        }
      });

    },
    updateCouponDrawer(val){
      this.couponDrawer = val
    },
    updateCouponList(index){
      this.couponList[index]['flag'] = 1
    }

  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.productDetails::v-deep{
  background: #fff;
  padding: 40px 0;
  min-height: 500px;
  .productDetails_breadcrumb{
    font-size: 15px;
    color: #999;
    letter-spacing: .5px;
    margin-bottom: 15px;
    span{
      display: inline-block;
      cursor: pointer;
      margin: 0 5px;
    }
    .span{
      color: $redColor;
    }
  }
  .productDetails_info{
    display: flex;
    margin-bottom: 30px;
    .imgList{
      width: 380px;
      margin-right: 20px;
      .bigImg{
        width: 380px;
        height: 380px;
        border: 1px solid #ddd;
        border-radius: 5px;
        margin-bottom: 10px;
        object-fit: contain;
        overflow: hidden;
        .el-image{
          width: 100%;
          height: 100%;
        }
        img{
          width: 100%;
          height: 100%;
          display: block;
        }
      }
      .imgList_ul{
        overflow: auto;
        padding-bottom: 10px;
      }
      /* 滾動條 */
      ::-webkit-scrollbar {
        width: 7px;
        height: 7px;
        background-color: #eee;
      }

      /*定义滚动条轨道 内阴影+圆角*/
      ::-webkit-scrollbar-track {
        border-radius: 10px;
        background-color: transparent;
      }

      /*定义滑块 内阴影+圆角*/
      ::-webkit-scrollbar-thumb {
        border-radius: 15px;
        background-color:#f7575e;
      }
      ul{
        display: inline-flex;
        li{
          width: 80px;
          height: 80px;
          border: 1px solid #ddd;
          margin-left: 5px;
          cursor: pointer;
          .el-image{
            width: 100%;
            height: 100%;
          }
          img{
            height: 100%;
            width: 100%;
            object-fit: contain;
            display: block;
          }
        }
        li:nth-child(1){
          margin-left: 0px;
        }
        li.active{
          border: 1px solid $redColor;
        }
      }
    }
    .right{
      flex:1;
      .p1{
        font-size: 14px;
        color: #333;
        display: flex;
        align-items: center;
        margin-bottom: 15px;
        img{
          width: 25px;
          height: 25px;
          border-radius: 50%;
          margin-right: 10px;
          display: block;
        }
      }
      .h1{
        color: #333;
        font-size: 22px;
        margin-bottom: 10px;
      }
      .p2{
        color: #333;
        font-size: 14px;
        margin-bottom: 15px;
      }
      .RushToBuy{
        display: flex;
        padding: 10px ;
        background: $redColor;
        justify-content: space-between;
        align-items: center;
        .left{
          font-size: 18px;
          color: #fff;
          display: flex;
          align-items: center;
          i{
            width: 30px;
            height: 30px;
            margin-right: 5px;
            display: inline-block;
            background-image: url(~@/assets/icons/time.png);
            background-repeat: no-repeat;
            background-position: center center;
            background-size: contain;
          }
        }
        .right{
          .span{
            margin-right: 10px;
          }
          font-size: 14px;
          color: #fff;
          display: flex;
          justify-content: flex-end;
          align-items: center;
        }
      }
      .price{
        border-top: 1px dashed #b5b5b5;
        border-bottom: 1px dashed #b5b5b5;
        background: #f6f6f6;
        padding: 10px 30px;
        font-size: 14px;
        color: #333;
        margin-bottom: 15px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        .price_left{
          flex:1
        }
        .span{
          color: $redColor;
          font-size: 26px;
          margin: 0 15px;
        }
        s{
          font-size: 14px;
          color: #999;
        }
      }
      .p3{
        color:#333;
        font-size: 14px;
        margin-bottom: 15px;
        .span1{
          min-width: 65px;
          display: inline-block;
          margin-right: 10px;
        }
        .span2{
          color: $redColor;
          margin: 0 5px;
          cursor: pointer;
        }
        .span3{
          background: $redColor;
          color:#fff;
          padding: 2px 5px;
        }
        .specifications{
          display: inline-block;
          li{
            border:1px solid #ebebeb;
            border-radius: 5px;
            font-size: 14px;
            color: #333;
            padding: 8px 20px;
            display: inline-block;
            cursor: pointer;
            margin-right: 10px;
          }
          li.active,li:hover{
            border: 1px solid $redColor;
            color: $redColor;
          }
          .display{
            background: #eee;
            color: #999;
            cursor: no-drop;
          }
          .display:hover{
            border: 1px solid #eee;
            color: #999;
          }
        }
      }
      .btn{
        display: flex;
        align-items: center;
        .el-button{
          padding: 15px 50px;
          border-radius: 10px;
          font-size: 20px;
          margin-right: 10px;
        }
        .buy{
          color: $redColor;
          background: #ffdfdf;
          border:2px solid $redColor
        }
        .buy:hover{
          color: #fff;
          background: $redColor;
        }
        .collection{
          margin-left: 40px;
          line-height:25px;
          display:flex;
          align-items: center;
          cursor: pointer;
        }
        .i_collection{
          width: 25px;
          height: 25px;
          margin-right:5px;
          display: inline-block;
          background-image: url(~@/assets/icons/icon_stars3.png);
          background-repeat: no-repeat;
          background-position: center center;
          background-size: contain;
          margin-top:-5px

        }
        .i_collection.active{
          background-image: url(~@/assets/icons/icon_stars4.png);
        }
        .disabled{
          background: #eee;
          color: #999;
          border:2px solid #ddd
        }
      }
    }
  }
  .productDetails_detail{
    display: flex;

    .left{
      width: 200px;
      margin-right: 20px;
      .brand{
        border: 1px solid #e7e7e7;
        display: flex;
        flex-flow: column;
        align-items: center;
        justify-content: center;
        width: 200px;
        height: 200px;
        margin-bottom: 20px;
        img{
          width: 70px;
          height: 70px;
          object-fit: contain;
          border-radius: 50%;
          display: block;
        }
        .p1{
          font-size: 14px;
          color: #333;
          margin:  10px 0;
        }
        .el-button{
          padding: 5px 10px;
          border-radius: 10px;
        }
      }
      .brand_list{
        border: 1px solid #e7e7e7;
        overflow: hidden;
        .shopList-type{
          grid-row-gap: 0;
          grid-column-gap: 0;
        }
        .p1{
          min-height: initial;
        }
      }

    }
    .right{
      flex:1;

      .right_div{
        border: 1px solid #e7e7e7;
        margin-bottom: 40px;
      }
      .productDetails_detail_table{
        background: #f7f7f7;
        span{
          padding: 15px 50px;
          display: inline-block;
          cursor: pointer;
          font-size: 16px;
        }
        span.active,
        span:hover{
          background: $redColor;
          color: #fff;
        }
      }
      .productDetails_detail_img{
        padding: 30px;
        text-align: center;
        img{
          max-width: 100%;
          display: block;
          margin: 0 auto;
        }
      }
      .productDetails_detail_comment{
        border-top: 1px solid #ddd;
        margin: 0 20px;
        padding: 20px 0;
        .title{
          display: flex;
          justify-content: space-between;
          align-content: center;
          margin-bottom: 10px;
          .span1{
            font-weight: bold;
            font-size: 16px;
            color: #333;
          }
          .span2{
            color: #999;
            font-size: 14px;
            cursor: pointer;
          }
        }
        .title_tag{
          margin-bottom: 10px;
          ul {
            li {
              background: #ffe7e3;
              color: #333;
              font-size: 14px;
              padding: 5px 10px;
              border-radius: 5px;
              margin-right: 10px;
              display: inline-block;
              margin-bottom: 5px;
            }
          }
        }
        .productDetails_detail_comment_ul{
          li{
            display: flex;
            margin-bottom: 10px;
            .img{
              width: 50px;
              height: 50px;
              display: inline-block;
              margin-right: 10px;
              border-radius: 50%;
              overflow: hidden;
              img{
                width: 100%;
                height: 100%;
                display: block;
              }
            }
            .right{
              flex:1;
              .p1{
                font-size: 14px;
                color: #333;
                margin-bottom: 5px;
                display: flex;
                align-items: center;
                .span{
                  margin-right: 10px;
                }
                i{
                  width: 18px;
                  height: 18px;
                  margin-right: 3px;
                  display: inline-block;
                  background-image: url(~@/assets/icons/icon_stars1.png);
                  background-repeat: no-repeat;
                  background-position: center center;
                  background-size: contain;
                }
                i.active{
                  background-image: url(~@/assets/icons/icon_stars4.png);
                }
              }
              .img_list{
                margin-top: 10px;
                display: flex;
                img{
                  width: 80px;
                  height: 80px;
                  object-fit: contain;
                  background: #ddd;
                  margin-right: 10px;
                }
              }
            }
          }
        }
      }
      .h1{
        font-size: 20px;
        color: #000;
        margin-bottom: 15px;
      }
    }
  }
}
</style>
