<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="晒单评论"
      left-text="" left-arrow @click-left="back"
    />
    <template v-for="(item,index) in order.get_order_list_product_models">
      <div class="order-container" v-if="!(order.refund_status == 5 && item.refund_count == item.count && item.refund_count > 0)">

        <div class="address-container flexContainer flexCenter marginB5" >
          <div class="order-detail-top">
            <img
              :src=getImg(item.pic)
              alt=""
            >
          </div>
          <div class="flexAuto">
            <div>
              <van-rate
                void-icon="star"
                void-color="#eee"
                v-model="stars[index]"
              />
            </div>
            <div style="color: #999">{{item.name}}</div>
          </div>
        </div>
        <div class="marginB5">分享你的使用体验吧</div>

        <div class="address-container">
          <div>
            <textarea class="comment-text" placeholder="亲，写点评论吧，你的评级对其他买家有很大的帮助的~" v-model.trim="contents[index]" maxlength="200" @keyup="limitCount(contents[index])"></textarea>
          </div>
          <div style="float: right"><span>{{count}} / {{surplusCount}}</span></div>
          <!--        <div class="marginB10">-->
          <!--          <van-uploader v-model="fileList" multiple :max-count="10" />-->
          <!--        </div>-->
          <!--        <div>-->
          <!--          <van-checkbox v-model="checked">匿名评价</van-checkbox>-->
          <!--        </div>-->
        </div>
        <!--      <div class="address-container flexContainer flexCenter marginB5">-->
        <!--        <div class="order-detail-top2">-->
        <!--          物流服务-->
        <!--        </div>-->
        <!--        <div class="flexContainer flexAuto">-->
        <!--          <van-rate-->
        <!--            v-model="value2"-->
        <!--            allow-half-->
        <!--            void-icon="star"-->
        <!--            void-color="#eee"-->
        <!--          />-->
        <!--        </div>-->
        <!--      </div>-->

      </div>
    </template>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="saveComments()">提交</div>
    </div>

  </div>
</template>

<script>
import {getImgUrl} from "@/api/api.js"
import {getOrderDetail} from "@/api/shop/order";
import {saveComments} from "@/api/shop/comment"
import chat from "@/assets/icon/chat.png"
import {Notify} from "vant";
import {addStockOut} from "../../../ruoyi-ui/src/api/erp/stockOut";
import {getCurrency} from "@/api/api"

export default {

  name: 'commissionLists',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      canSave: true,
      radio: '1',
      value: 0,
      value2: 0,
      fileList: [],
      checked: false,
      order:{},
      comments:[],
      stars: [],
      contents:[],
      id:0,
      count: 0,
      surplusCount: 200
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initOrderDetail();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    limitCount(data){
      const length = data.toString().length;
      this.count = length;
      this.surplusCount = 200 - this.count;
    },
    saveComments(){
       if (!this.canSave){
         return false;
       }
       this.canSave = false;
      if (this.stars.length < this.order.get_order_list_product_models.length){
        Notify({type: 'warning', message: '你有商品未评价,请评价后再提交'});
        this.canSave = true;
        return false;
      }
      for (let i = 0; i < this.order.get_order_list_product_models.length; i++) {
        const data = this.order.get_order_list_product_models[i];
        if(this.order.refund_status == 5 && data.refund_count == data.count && data.refund_count > 0){
          continue;
        }
        const comment = {id: null,product_id: null,warehouse_type: null,comment_content:null,comment_star:null};
        comment.id = this.id;
        comment.product_id = data.product_id;
        comment.warehouse_type = this.order.warehouse_type;
        comment.comment_content = this.contents[i];
        comment.comment_star = this.stars[i];
        console.log("comment:" + JSON.stringify(comment));
        this.comments.push(comment);
      }
      // for (let i = 0; i < this.comments.length; i++) {
      //   const data = this.comments[i];
      //   if (data.comment_content && data.comment_star){
      //     Notify({type: 'warning', message: '你有商品未评价,请评价后再添加'});
      //     return false;
      //   }
      // }
      saveComments(this.comments).then(response => {
        if(response.data.body.success){
          Notify({type: 'success', message: '评价成功'});
          this.canSave = true;
          this.$router.back()
        }else {
          Notify({type: 'warning', message: '评价失败'});
          this.canSave = true;
          this.$router.back()
        }
      })
    },
    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    initOrderDetail(){
      const id = this.$route.params.id;
      this.id = this.$route.params.id,
      getOrderDetail({id:id}).then(response => {
        this.order = response.body;
        console.log("this.order:" + JSON.stringify(this.order))
      });
    },
    back() {
      this.$router.back()
    },
    add() {
      this.$router.push('/verifiedEdit')
    },
    change(index) {
      this.$router.push('/commissionDetail')
    }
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
.cart-header-right {
  color: #fff;
}
.cart-body {
  padding: 0 15px 0;
}
.bg-extend {
  background: @primary-color;
  width: 100%;
  height: 70px;
  border-bottom-right-radius: 20px;
  border-bottom-left-radius: 20px;
  padding: 0 15px;
}
.cart-footer {
  max-width: 750px;
  position: fixed;
  bottom: 0px;
  padding: 10px 15px;
  background: #fff;
  width: 100%;
  box-shadow: 0 0 5px #ccc;
}
.cart-btn {
  width: 100%;
  height: 36px;
  line-height: 36px;
  color: #fff;
  text-align: center;
  background: #e62129;
  border-radius: 5px;
}
.cart-total {
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-start;
  font-size: 12px;
  margin-right: 10px;
  span {
    color: #e62129;
    font-size: 16px;
    margin-right: 10px;
  }
}
.sub-warehouse {
  margin: 0 10px 10px;
}
.order-container {
  margin: 15px 15px 10px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 20px;
  margin-bottom: 15px;
}
.marginB5 {
  margin-bottom: 5px;
}
.marginB10 {
  margin-bottom: 10px;
}
.address-container-list {
  padding: 0px 0 10px 10px;
  border-bottom: 1px solid #f4f4f4;
}
.address-container-list:last-child {
  padding-bottom: 0px;
  border-bottom: none;
}
.address-title {
  font-weight: 600;
  font-size: 15px;
  margin-bottom: 5px;
}
.address-left {
  img {
    width: 20px;
    margin-right: 5px;
  }
}
.address-right {
  img {
    width: 8px;
    margin-left: 10px;
  }
}
.address-center {
  line-height: 25px;
}
.init-address {
  padding: 2px 10px;
  color: #fff;
  background: #fe6f61;
  border-radius: 10px;
  font-size: 12px;
}

.cart-list-left {
  img {
    width: 75px;
    height: 75px;
    margin-right: 10px;
    object-fit: contain;
  }
}
.cart-list {
  border-bottom: 1px solid #f4f4f4;
  padding-bottom: 10px;
}
.cart-list:last-child {
  padding-top: 10px;
  border-bottom: none;
}
.cart-list-right-title {
  font-weight: 500;
  line-height: 20px;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 5px;
}
.cart-list-right-top-right {
  margin-left: 10px;
  text-align: right;
}
.cart-list-right-total {
  color: #999;
}
.coupon-left {
}
.coupon-right {
  justify-content: flex-end;
  color: #999;
}
.goods-list {
  margin-bottom: 5px;
  color: #333;
  .address-right {
    color: #333;
  }
}
.amount-red {
  color: #e62129 !important;
}
.order-detail-top {
  width: 80px;
  height: 80px;
  border-radius: 5px;
  overflow: hidden;
  margin-right: 10px;
  img {
    width: 80px;
    height: 80px;
    object-fit: contain;
  }
}
.order-detail-top2 {
  width: 80px;
  margin-right: 10px;
}
.order-detail-top-name {
  margin-bottom: 5px;
  span {
    margin-right: 10px;
  }
}
.order-detail-top-address {
  color: #999;
}
.address-handle {
  font-size: 12px;
  img {
    width: 17px;
    margin-right: 5px;
  }
}
.address-handle-btn {
  margin-right: 15px;
}
.order-detail-bottom {
  font-size: 12px;
}
.cart-header-right {
  color: #fff;
}
.commission-detail-list-amount {
  font-size: 22px;
}
.comment-text{
  width: 100%;
  min-height: 100px;
  line-height: 20px;
  border: none;
  color: #333;
  margin-bottom: 10px;
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>

