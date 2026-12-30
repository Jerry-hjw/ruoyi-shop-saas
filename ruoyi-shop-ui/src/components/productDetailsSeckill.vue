<template>
  <div class="allContainerButton">
    <div class="detail_header">
      <div class="detail_header_top">
        <div class="back" @click="back()"></div>
        <div class="follow" @click="clickFollow()" :class="[followed ? 'followed' : 'follow']"></div>
<!--        <div class="share"></div>-->
      </div>
      <van-swipe class="my-swipe" :autoplay="3000" indicator-color="white">
        <van-swipe-item v-for="(obj, index) in pics" :key=index>
          <img :src=getImgUrl(obj) alt="">
        </van-swipe-item>
      </van-swipe>
    </div>
    <div class="detail_main">
      <div class="detail_main_title">
        <!-- <h1 class="h1">
          {{getCurrencyType()}} 139.00
          <s>{{getCurrencyType()}}268.00</s>
        </h1> -->
        <div class="h1_snapUp">
          <div class="left">
            秒杀价 {{getCurrencyType()+ ' ' +toFixedPrice(productObj.price)}}
            <template v-if="productObj.name && productObj.name.indexOf('箱') != -1"> ({{ formatPrice(productObj).single_price }} * {{ formatPrice(productObj).num }})</template>
            <s>零售价 {{getCurrencyType()+ ' ' + toFixedPrice(productObj.original_price)}}
            <template v-if="productObj.name && productObj.name.indexOf('箱') != -1"> ({{ formatPrice(productObj).original_price }} * {{ formatPrice(productObj).num }})</template>
            </s>
          </div>
          <div class="right">
            <span class="span"><i class="i_clock"></i> 距离结束还剩</span>
            <van-count-down :time="time" class="clock" @finish="finish">
              <template #default="timeData">

                <span class="block">{{ timeData.days }}</span>
                <span class="colon">天</span>
                <span class="block">{{ timeData.hours }}</span>
                <span class="colon">:</span>
                <span class="block">{{ timeData.minutes }}</span>
                <span class="colon">:</span>
                <span class="block">{{ timeData.seconds }}</span>
              </template>
            </van-count-down>
          </div>
        </div>
        <div class="text">
          <p class="p1">
            {{productObj.name}}
          </p>
          <p class="p2">
            <span >{{productObj.sub_title}}</span>
            <span class="span">
              销量 {{productObj.sales || 0}}
            </span>
          </p>
<!--          <div class="tag_list">-->
<!--            <span>活动</span>-->
<!--            <span>活动名称</span>-->
<!--          </div>-->
        </div>

      </div>
      <div class="detail_main_div">
        <div class="block" v-if="productObj.tax && productObj.tax != 0">
          <div class="tax">
            <span class="span1">税费</span>
              <span class="tax-right">进口税：预计{{getCurrencyType()+ ' ' + toFixedPrice(productObj.tax)}}</span>
          </div>
        </div>
        <div class="block" v-if="couponDetail && couponDetail != null">
          <div class="detail_discount" @click="openCoupon">
            <span class="span1">领券</span>
            <div class="flex">
              <span class="span2">{{couponDetail}}</span>
            </div>
            <i class="i_more"></i>
          </div>
        </div>
        <div class="block detail_distribution" :class="warehouseType==1?'domesticWarehouse':warehouseType==2?'overseasWarehouse':'bondedWarehouse'">
          <div class="tax">
            <span class="span1">配送：</span>
            <span class="tax-right" v-if="warehouseType==1">国内仓直邮</span>
            <span class="tax-right" v-if="warehouseType==0">保税仓直邮</span>
            <span class="tax-right" v-if="warehouseType==2">海外仓自提</span>
          </div>
         <div class="detail_distribution_notice" @click="distributionNotice">
           <img src="~@/assets/icon/icon_distribution_notice.gif" alt="" v-if="warehouseType==0 || warehouseType==2">
           查看须知
         </div>
        </div>
        <div class="block" @click="go('/brand/'+productObj.brand_id)">
          <div class="detail_name">
            <div class="left">
              <img :src=getImgUrl(productObj.brand_pic) alt="">
              {{productObj.brand_name}}
            </div>
            <div class="right">
              进入品牌
              <i class="i_more"></i>
            </div>
          </div>
        </div>
        <div class="block detail_comment">
          <h1 class="h1 h1noneB">
            <span class="span">
              商品评价
              <b>({{comments.total_comments}})</b>
            </span>
            <div class="right" @click="toCommentAll">
              查看全部
              <i class="i_more"></i>
            </div>
          </h1>
          <!-- <div class="tag"> -->
<!--            <ul>-->
<!--              <li>只看有图(88)</li>-->
<!--              <li>物美(8)</li>-->
<!--              <li>五星 ({{comments.five_star_comments}})</li>-->
<!--              <li>四星 ({{comments.four_star_comments}})</li>-->
<!--              <li>三星 ({{comments.three_star_comments}})</li>-->
<!--              <li>二星 ({{comments.two_star_comments}})</li>-->
<!--              <li>一星 ({{comments.one_star_comments}})</li>-->
<!--            </ul>-->
          <!-- </div> -->
          <div class="detail_comment_ul" v-for="comment in comments.get_comments_list_models">
            <ul>
              <li>
                <h1>
                  <img :src="defaultIcon" alt="" v-if="comment.icon == null">
                  <img :src="getImgUrl(comment.icon)" v-else>
                  <span>{{comment.member_name}}</span>
                  <span style="margin-left: 30px"><van-rate v-model="comment.comment_star" readonly size="16px"  /></span>
                </h1>
                <p>
                  {{comment.comment_content}}
                </p>
              </li>
<!--              <li>-->
<!--                <h1>-->
<!--                  <img src="@/assets/img4.jpg" alt="">-->
<!--                  李华-->
<!--                </h1>-->
<!--                <p>-->
<!--                  东西质量非常好，与卖家描述的完全一致，非常满意,真的很喜欢，完全超出期望值，发货速度非常快，包装非常仔细、严实，物流公司服务态度很好，运送速度很快，很满意的一次购物。-->
<!--                </p>-->
<!--              </li>-->
            </ul>
          </div>
        </div>
        <div class="block introduction">
          <h1 class="h1">商品介绍</h1>
<!--          <div class="Notice">-->
<!--            <img src="../assets/pic_xuzhi_bond.png" alt="" v-if="warehouseType == 0">-->
<!--            <img src="../assets/pic_xuzhi_domestic.png" alt="" v-if="warehouseType == 1">-->
<!--            <img src="../assets/pic_xuzhi_overseas.png" alt="" v-if="warehouseType == 2">-->
<!--          </div>-->
          <div v-html='productObj.detail_html'>
          </div>
          <div class="Notice">
            <!--            <img src="../assets/product_foot_bond.jpg" alt="" v-if="warehouseType == 0">-->
            <!--img src="../assets/product_foot_domestic.jpg" alt="" v-if="warehouseType == 1"-->
            <!--            <img src="../assets/product_foot_overseas.jpg" alt="" v-if="warehouseType == 2">-->
          </div>
        </div>

      </div>
    </div>
    <div class="detail_buy">
      <div class="detail_buy_div">
        <i class="detail_cart" @click="go('/cart')"></i>
        <template v-if="productObj.status == 0">
          <van-button>已下架</van-button>
        </template>
        <template v-else>
          <template v-if="sku.stock_num < 1">
            <van-button disabled class="detail_grey">已售罄</van-button>
          </template>
          <template v-else>
            <van-button class="detail_cart_btn" @click="buy(0)" >加入购物车</van-button>
            <van-button @click="buy(1)" >立即购买</van-button>
          </template>
        </template>
      </div>
    </div>
    <van-sku
      v-model="show"
      :sku="sku"
      :goods="goods"
      :quota="quota"
      :quota-used="quotaUsed"
      :hide-stock="sku.hide_stock"
      reset-stepper-on-hide
      reset-selected-sku-on-hide
      class="detail_sku"
      @buy-clicked="onBuyClicked"
      @add-cart="onAddCartClicked"
      @sku-selected="skuSelected"
    >
      <template #sku-header="props" >
        <template v-if="props.selectedSkuComb">
          <div class="sku_header">
            <div class="sku_img">
              <img :src="props.selectedSkuComb.imgUrl" alt="" v-if="!sku.none_sku">
              <img :src="goods.picture" alt="" v-if="sku.none_sku">
            </div>
            <div class="sku_text">
              <div class="sku_h1">
                <span class="span"></span>{{getCurrencyType()+ ' ' + props.price}}</div>
              <div class="sku_p1">剩余 {{props.selectedSkuComb.stock_num}} {{productObj.unit}}</div>
              <div class="sku_p1">{{props.selectedText}}</div>
            </div>
          </div>
        </template>
      </template>
    </van-sku>
    <van-popup v-model="coupon"  closeable round position="bottom" :style="{ height: '50%' }" >
      <CouponList :coupon-list="couponList"/>
    </van-popup>
    <!-- <CustomerService /> -->
  </div>
</template>

<script>
  import {getCurrency, getPlatFormType} from "@/api/api";
  import { getImgUrl } from "@/api/api"
  import {addCartItem, placeOrderBuyNow} from "@/api/shop/productDetails"
  import { getSeckillProductDetail } from "@/api/shop/seckill"
  import tabbar from "@/layouts/tabbar"
  import {getMemberCartItem} from "@/api/shop/cart";
  import { Dialog } from 'vant'
  import {addCollect, cancelCollect, judgeProductCollection} from "@/api/shop/collection";
  import { getComments } from "@/api/shop/comment"
  import defaultIcon from "@/assets/icon/icon_header.png";
  import {getCouponByProductId} from "@/api/shop/coupon";
  import CouponList from "@/layouts/couponListTwo";
  import {toFixed, formatPrice} from "@/utils/common";
  import CustomerService from "@/components/customerService"

  export default {
    name: 'productDetailsSeckill',
    mixins: [],
    components: {
      Tabbar: tabbar,
      CouponList,
      CustomerService
    },
    props: {},
    data() {
      return {
        defaultIcon: defaultIcon,
        productId: null,
        comments: {},
        activityProductId:null,
        warehouseType: null,
        productObj:{},
        pics:[],
        time: 60000,
        show:false,
        sku: {
          tree: [
          ],
          list: [
          ],
          price: null, // 默认价格（单位元）
          stock_num: null, // 商品总库存
          collection_id: null, // 无规格商品 skuId 取 collection_id，否则取所选 sku 组合对应的 id
          none_sku: false, // 是否无规格商品
          hide_stock: false // 是否隐藏剩余库存
        },
        goods: {
          // 默认商品 sku 缩略图
          picture: 'https://img.yzcdn.cn/upload_files/2017/02/21/FjKTOxjVgnUuPmHJRdunvYky9OHP.jpg!100x100.jpg'
        },
        quota:0, // 限购数，0 表示不限购
        quotaUsed: 0, // 已经购买过的数量
        followed: false, // 收藏
        coupon: false,
        couponList:[],
        couponDetail:null,
        isNormal:true,
        isLogin:false,
        isFullPath:false,
      }
    },
    computed: {},

    watch: {},

    // activated() {
    //   if (!this.$route.meta.isUseCache) {
    //     this.initProductDetail();
    //   }
    // },

    beforeRouteLeave (to, from, next) {
      if (to.name === 'index') {
        to.meta.isUseCache = true;
      }
      if (to.name === 'brand') {
        to.meta.isUseCache = false;
      }
      next();
    },

    created() {
      this.initProductDetail();
    },

    beforeRouteEnter (to, from, next) {
      next(vm=>{          //  这里的vm指的就是vue实例，可以用来当做this使用
        console.log(from)
        if (from.path === '/login') {
          vm.isLogin = true;
        }
        if (from.path === '/') {
          vm.isFullPath = true;
        }
      })
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
      //单支价格
      formatPrice,
     getCurrencyType(){
        return getCurrency();
      },
      toCommentAll(){
        this.$router.push({name: 'commentAll',query: {productId: this.productId,warehouseType: this.warehouseType}})
      },
      openCoupon() {
        this.coupon = true
      },
      initComments(){
        const params = { product_id:this.productId,warehouse_type:this.warehouseType,current_page:1,page_size:2};
        getComments(params).then(response => {
          console.log("response:" + JSON.stringify(response));
          this.comments = response.data.body;
        })
      },
      back() {
        if(this.isLogin){
          this.$router.go(-3)
        }else if(this.isFullPath){
          this.$router.push("/index")
        }else{
          this.$router.back()
        }
      },
      initProductDetail(){
        var id = this.$route.params.id;
        this.activityProductId = id;
        getSeckillProductDetail({id:id}).then(response => {
          this.productObj = response.body;
          this.productId = this.productObj.id;
          console.log("productId:" + JSON.stringify(this.productId));
          if(this.productObj.detail_html != null){
            let reg = new RegExp('profile/','g')
            this.productObj.detail_html = this.productObj.detail_html.replace(reg,getImgUrl()+'/profile/');
          }
          if(this.productObj.pic != null && this.productObj.pic){
            if(this.productObj.pic.indexOf(",") != -1){
              this.pics = this.productObj.pic.split(",")
            }else{
              this.pics.push(this.productObj.pic)
            }
            console.log("this.pics:",this.pics)
            this.goods.picture = this.getImgUrl(this.pics[0]);
            console.log("this.goods:",this.goods)
          }
          this.time = this.productObj.time;
          this.warehouseType = this.productObj.warehouse_type;
          this.setSku(this.productObj);

          this.initComments();
          // 判斷該商品是否已收藏
          this.initFollowed();
          this.initCoupon();
        });
      },
      getImgUrl(name){
        return getImgUrl() + name;
      },
      onBuyClicked(sku) {
        // this.$toast('buy:' + JSON.stringify(sku));
        console.log(sku)
        let param = {};
        param.product_id=this.productObj.id;
        param.activity_id=this.activityProductId;
        if(this.productObj.spec_type === 1){
          param.sku_id=sku.selectedSkuComb.id;
        }
        param.warehouse_type=this.productObj.warehouse_type;
        param.quantity=sku.selectedNum;
        param.activity_type=2;
        placeOrderBuyNow(param).then(response => {
          console.log("placeOrderBuyNow::",response)
          if(response.head.code == "00"){
            this.$router.push("/placeOrder");
          }else{
            Dialog.alert({
              message: response.head.message,
              confirmButtonText:"确定",
              confirmButtonColor:"#000"
            }).then(() => {
              // on close
            })
          }
        });
      },
      onAddCartClicked(sku) {
        // this.$toast('buy:' + JSON.stringify(sku));
        console.log(sku)
        let param = {};
        param.product_id=this.productObj.id;
        param.activity_id=this.activityProductId;
        if(this.productObj.spec_type === 1){
          param.sku_id=sku.selectedSkuComb.id;
        }
        param.warehouse_type=this.productObj.warehouse_type;
        param.quantity=sku.selectedNum;
        param.activity_type=2;
        addCartItem(param).then(response => {
          console.log("getProductDetail::",response)
          if(response.head.code == "00"){
            Dialog.alert({
              message: response.head.message,
              confirmButtonText:"确定",
              confirmButtonColor:"#000"
            }).then(() => {
              // on close
            })
          }
        });
      },
      clickFollow() {
        if (this.followed) {
          const params = {
            'type': 2,
            'seckill_product_id': this.$route.params.id,
          };
          cancelCollect(params).then(response => {});
          this.followed = false;
        } else {
          const params = {
            'type': 2,
            'warehouse_type': this.productObj.warehouse_type,
            'product_id': this.productObj.id,
            'seckill_product_id': this.$route.params.id,
          };
          addCollect(params).then(response => {});
          this.followed = true;
        }
      },
      initFollowed() {
        const params = {
          'type': 2,
          'seckill_product_id': this.$route.params.id,
        };
        judgeProductCollection(params).then(response => {
          console.log('judgeProductCollection response', response)
          this.followed = response.data.body.collected;
        });
      },
      buy(type){
        if(this.isNormal){
          if(this.productObj.spec_type === 0 && type === 0){
            if(this.sku.stock_num < 1){
              Dialog.alert({
                message: "库存不足",
                confirmButtonText:"确定",
                confirmButtonColor:"#000"
              }).then(() => {
                // on close
              })
              return ;
            }
            this.onAddCartClicked({selectedNum: 1})
          }else{
            this.show = true
          }
        }
      },
      go(page) {
        this.$router.push(page);
      },
      skuSelected(skuValue, selectedSku, selectedSkuComb){
        if(skuValue.selectedSkuComb){
        }
        console.log(skuValue.selectedSkuComb)
      },
      setSku(obj){
        let sku = this.sku;
        if(obj.spec_type === 1){
          var tree = [];
          let getSkuList = obj.get_product_detail_sku_model_list;
          var list = [];
          for(var i = 0;i<getSkuList.length;i++){
            var sl = {};
            sl.id = getSkuList[i].sku_id;
            sl.price = getSkuList[i].price * 100;
            sl.stock_num = getSkuList[i].stock_num;
            sl.imgUrl = this.getImgUrl(getSkuList[i].pic);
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
        sku.price = this.toFixedPrice(obj.price);
        sku.stock_num = obj.stock;
        console.log("sku:::;",sku)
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
      toFixedPrice(value){
        return toFixed(value)
      },
      skuPropSelected(propValue, selectedProp, selectedSkuComb){
        console.log("this.propValue",propValue)
        console.log("this.selectedProp",selectedProp)
        console.log("this.selectedSkuComb",selectedSkuComb)
      },
      initCoupon(){
        getCouponByProductId({product_id:this.productId}).then(response => {
          console.log("getCouponByProductId::",response)
          this.couponList = response.body.coupon_by_product_detail_model_list;
          this.setCouponDetail();
        });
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
      finish(){
        this.productObj.status = 0
        this.isNormal = false;
      },
      distributionNotice(){
        var html = ''
        if(this.warehouseType==0){
          html = `1、根据海关政策：单笔交易限值为人民币5000元，个人年度交易额限值为人民币26000元；\n2、根据海关政策：购买人需要提供身份证号码、真实姓名等信息进行报关；\n3、限值以内的进口商品，跨境电商综合税17.89%（葡萄酒）、28.88%（烈酒）、9.1%（酒具用品）。\n`
        }else if(this.warehouseType==1){
          html = `1、由于商品的特殊性，在商品收货后不可申请退货退款。\n`
        }else if(this.warehouseType==2){
          html = `1、海外仓仅限澳门和香港门店自提或他人代提，请谨慎下单；\n2、提货时间：周一至周日11：00至22：00；\n3、提货地址：澳门黑沙环马揸度博士大马路31-55号海景豪园店铺C；\n4、订单付款成功后10天如未提取的订单货品，将自动转入存仓模式。仓储费按月计收；\n5、提货预约电话：+853 2843 6796 ，请提前预约提货。\n`
        }
        Dialog.alert({
          message: html,
          theme: 'round-button',
          confirmButtonColor: '#f7575e',
          messageAlign:'left',
        }).then(() => {
          // on close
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
  .i_more{
    width: 15px;
    height: 15px;
    display: inline-block;
    background: url('~@/assets/icon/icon_right.png');
    background-position: center center;
    background-size: contain;
    background-repeat: no-repeat;
  }
  .detail_header{
    position: relative;
    z-index: 1;
    padding-bottom: 100%;
    height: 0px;
    .detail_header_top{
      position: absolute;
      width: 100%;
      z-index: 1;
      padding-bottom: 100%;
      height: 0px;
      .back,.follow,.share{
        width: 30px;
        height: 30px;
        background: rgba(51, 51, 51, 0.8);
        display: inline-block;
        border-radius: 50%;
        background-repeat: no-repeat;
        background-position: center center;
        position: absolute;
        top: 10px;
      }
      .back{
        background-size: auto 50%;
        background-image: url('~@/assets/icon/icon_left2.png');
        left: 10px;
        background-position: 9px 7px;
      }
      .follow{
        background-size: 60% auto;
        background-image: url('~@/assets/icon/icon_star.png');
        right: 10px;
      }
      .followed{
        background-size: 60% auto;
        background-image: url('~@/assets/icon/icon_stars2.png');
        right: 10px;
      }
      .share{
        background-size: 60% auto;
        background-image: url('~@/assets/icon/icon_share.png');
        right: 10px;
      }
    }
    .my-swipe{
      position: absolute;
      width: 100%;
      height: 100%;
      left: 0px;
      top: 0px;
      img{
        width: 100%;
        height: 100%;
        display: block;
      }
    }
  }
  .detail_main{
    position: relative;
    z-index: 2;
    margin-top: -30px;
    .detail_main_title{
      .h1{
        border-radius: 30px 30px 0 0;
        font-size: 20px;
        color: @red-color3;
        background: #fff;
        padding: 15px 15px 0;
        s{
          font-size: 14px;
          font-weight: normal;
          color: #999;
          margin-left: 5px;
        }
      }
      .h1_snapUp{
        border-radius: 30px 30px 0 0;
        font-size: 18px;
        color: #fff;
        background: @red-color;
        padding: 15px 15px 5px;
        display: flex;
        justify-content: space-between;
        s{
          display: block;
          font-size: 15px;
          color: #ed9ea1;
          margin-top: 5px;
        }
        .right{
          text-align: left;
          display: flex;
          flex-direction: column;
          justify-content: flex-end;
          .sale{
            font-size: 12px;
            font-weight: normal;
            text-align: right;
            margin-right: 5px;
            margin-bottom: 5px;
            margin-top: 5px;
          }
          .span{
            font-size: 14px;
            display: block;
            margin-bottom: 5px;
          }
          .i_clock {
            width: 14px;
            height: 14px;
            display: inline-block;
            background: url('~@/assets/icon/icon_clock.png');
            background-size: contain;
            background-position: center center;
            margin-right: 2px;
            vertical-align: middle;
            margin-top: -3px;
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
              color: #fff;
            }

            .block {
              display: inline-block;
              width: 22px;
              color: #fff;
              font-size: 12px;
              text-align: center;
              background-color: #f9797e;
              border-radius: 5px;
              font-weight: 400;
            }
          }
        }
      }
      .text{
        background: #fff;
        padding:5px 15px 15px;
        .p1{
          color: #333;
          font-size: 16px;
          margin-bottom: 5px;
        }
        .p2{
          color: #999;
          font-size: 14px;
          margin-bottom: 5px;
          display: flex;
          justify-content: space-between;
        }
        .tag_list{
          span{
            color: @red-color3;
            border:1px solid @red-color3;
            font-size: 12px;
            padding: 2px 5px;
            border-radius: 3px;
          }
        }
      }

    }
    .detail_main_div{
      padding: 15px;
      .block{
        background: #fff;
        border-radius: 10px;
        margin-bottom: 15px;
        padding: 10px;
      }
      .tax{
        display: flex;
        align-items: center;
        .span1{
          font-size: 14px;
          font-weight: bold;
          margin-right: 5px;
        }
        .tax-right{
          font-size: 13px;
        }
      }
      .detail_discount{
        display: flex;
        .span1{
          font-size: 14px;
          font-weight: bold;
          margin-right: 5px;

        }
        .span2{
          color: @red-color3;
          font-size: 13px;
          line-height: 21px;
        }
        .flex{
          flex:1;
          .p{
            font-size: 13px;
            margin-bottom: 7px;
          }
        }
        .tag{
          background: #ffe7e3;
          color: @red-color3;
          font-size: 12px;
          padding: 3px 5px;
          border-radius: 4px;
          margin-right: 5px;
        }
        .i_more{
          margin-top: 3px;
        }
      }
      .detail_distribution{
        display: flex;
        justify-content: space-between;
        background-repeat: no-repeat;
        background-position: right bottom;
        background-size: auto 60%;
        color: #fff;
        padding: 10px 10px;
        align-items: center;
      }
      .detail_distribution.domesticWarehouse{
        background-image: url('~@/assets/icon/icon_domesticWarehouse.png');
        background-color: #26c0b7;
      }
      .detail_distribution.bondedWarehouse{
        background-color: #f7575e;
        background-image: url('~@/assets/icon/icon_bondedWarehouse.png');
      }
      .detail_distribution.overseasWarehouse{
        background-image: url('~@/assets/icon/icon_overseasWarehouse.png');
        background-color: #7524b9;
      }
      .detail_distribution_notice{
        cursor: pointer;
        text-decoration: underline;
        align-items: center;
        display: flex;
        img{
          width: 45px;
          margin-right: 5px;
        }
      }
      .detail_name{
        display: flex;
        justify-content: space-between;
        align-items: center;
        .left{
          display: flex;
          align-items: center;
          font-size: 14px;
          color: #000;
          font-weight: bold;
          img{
            width: 30px;
            height: 30px;
            border-radius: 50%;
            margin-right: 5px;
            object-fit: cover;
          }
        }
        .right{
          color: #999;
          font-size: 12px;
          display: flex;
          align-items: center;
          .i_more{
            margin-left: 5px;
          }
        }

      }
      .detail_comment{
        .h1{
          font-size: 16px;
          color: #000;
          display: flex;
          justify-content: space-between;
          margin-bottom: 10px;
          b{
            font-size: 14px;
          }
          .right{
            color: #999;
            font-size: 12px;
            display: flex;
            align-items: center;
            font-weight: normal;
            .i_more{
              margin-left: 5px;
            }
          }
        }
        .h1noneB{
          margin-bottom: 0;
        }
        .tag{
          margin-bottom: 10px;
          ul{
            li{
              background: #ffe7e3;
              color: #333;
              font-size: 12px;
              padding: 3px 5px;
              border-radius: 4px;
              margin-right: 5px;
              display: inline-block;
              margin-bottom: 5px;
            }
          }
        }
        .detail_comment_ul{
          ul{
            li{
              border-bottom: 1px solid #f0f0f0;
              padding-bottom: 10px;
              margin-bottom: 10px;
              h1{
                display: flex;
                align-items: center;
                font-size: 14px;
                color: #000;
                margin-bottom: 5px;
                img{
                  width: 30px;
                  height: 30px;
                  border-radius: 50%;
                  margin-right: 5px;
                }
              }
              p{
                font-size: 13px;
                color: #666;
              }
            }
            li:nth-last-child(1){
              border-bottom: 0px;
              margin-bottom: 0px;
            }
          }
        }

      }
      .introduction{
        .h1{
          font-size: 16px;
          color: #000;
          margin-bottom: 10px;
        }
        img{
          width: 100%;
          display: block;
        }
        /deep/ img{
          width: 100%;
          display: block;
        }
      }


    }

  }
  .detail_buy{
    width: 100%;
    max-width: 750px;
    position:fixed;
    bottom:0px;
    background: #f3f3f6;
    padding-top: 5px;
    padding-bottom: 5px;
    z-index: 3;
    .detail_buy_div{
      display: flex;
      height: 55px;
      padding: 0 25px;
    }
    .detail_cart{
      width: 60px;
      height: 100%;
      background: url('~@/assets/icon/menu/icon_cart_on.png');
      background-color: #fff;
      background-size: 50% auto;
      background-position: center center;
      background-repeat: no-repeat;
      display: inline-block;
      margin-right: 10px;
      border-radius: 10px;
    }
    .van-button{
      flex:1;
      display: flex;
      justify-content: center;
      align-items: center;
      height: 100%;
      font-size: 14px;
      color: #fff;
      background: @red-color3;
    }
    .detail_cart_btn{
      background: #ff8917;
      margin-right: 5px;
    }
    .detail_grey{
      background: #adadad;
      color: #fff;
    }
  }
  .detail_sku{
    /deep/ .van-sku-messages{
      display: none;
    }
    /deep/ .van-sku__goods-price{
      color: #f45033;
    }
    /deep/ .van-sku__stock-num--highlight{
      color: #f45033;
    }
    ///deep/ .van-sku-actions{
    //  padding:0px;
    //  .van-button--danger{
    //    display: none;
    //  }
    //  .van-button{
    //    border-radius: 0px;
    //    width: 100%;
    //    background: #f4bd41;
    //    font-size: 16px;
    //    height: 50px;
    //  }
    //}
    /deep/ .sku_header{
      display: flex;
      -ms-flex-negative: 0;
      flex-shrink: 0;
      margin: 0 16px;
    }
    /deep/ .sku_img{
      flex-shrink: 0;
      width: 96px;
      height: 96px;
      margin: 12px 12px 12px 0;
      overflow: hidden;
      border-radius: 4px;
      img{
        display: block;
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }
    /deep/ .sku_text{
      display: flex;
      flex-direction: column;
      justify-content: flex-end;
      padding: 12px 20px 12px 0;
      .sku_h1{
        color: #f45033;
        font-weight: 500;
        font-size: 22px;
        vertical-align: bottom;
        .span{
          font-size: 16px;
          vertical-align: bottom;
        }
      }
      .sku_p1{
        margin-top: 8px;
        color: #969799;
        font-size: 12px;
        line-height: 16px;
      }
    }
  }
  .Notice{
    margin-bottom: 10px;
    img{
      width: 100%;
    }
  }
</style>

