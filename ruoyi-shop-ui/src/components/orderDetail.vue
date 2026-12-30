<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="订单详情"
      left-text="" left-arrow @click-left="back"
    />
    <div class="bg-extend"></div>
    <div class="order-container">
      <div class="address-container">
        <div class="goods-list">
          <div class="">订单状态：<span class="amount-red">{{getStatusName(order.status)}}</span>
<!--            <van-button type="danger" class="editOderBtn" @click="getAddressOrderEdit" v-if="order.status === 0 && order.warehouse_type !== 2">修改订单信息</van-button>-->
          </div>
        </div>
        <div class="goods-list">
          <div class="">订单编号：{{order.order_sn}}</div>
        </div>
        <div class="goods-list">
          <div class="">下单时间：{{order.create_time}}</div>
        </div>
        <div class="goods-list" v-if="order.payment_time != null">
          <div class="">支付时间：{{order.payment_time}}</div>
        </div>
        <div class="goods-list">
          <div class="">支付方式：{{formatPayType(order.pay_type)}}</div>
        </div>
        <div class="goods-list">
          <div class="">仓库类型：{{warehouseTypeFommat(order.warehouse_type)}}</div>
        </div>
      </div>

      <div class="address-container">
        <div class="cart-list flexContainer" v-for="item in order.get_order_list_product_models">
          <div class="cart-list-left"><img
              :src=getImg(item.pic)
              alt=""
            ></div>
          <div class="flexAuto cart-list-right">
            <div class="cart-list-right-top flexContainer">
              <div class="cart-list-right-title flexAuto"> {{item.name}}
                <br/>
                <span style="color: #999">{{item.sp_data_format}}</span>
              </div>

              <div class="cart-list-right-top-right">
                <div class="cart-list-right-amount">{{getCurrencyType()+ ' ' + item.price}}</div>
                <div class="cart-list-right-total">x{{item.count}}</div>
                <div class="cart-list-right-total" v-if="order.refund_status == 5 && item.refund_count == item.count && item.refund_count > 0"><span class="amount-red">退款成功</span></div>
                <div class="cart-list-right-total" v-if="order.refund_status == 5 && item.refund_count != item.count && item.refund_count > 0"><span class="amount-red">已退x{{item.refund_count}}</span></div>
              </div>
            </div>
          </div>

        </div>
      </div>

      <div class="address-container">
        <div class="goods-list flexContainer flexCenter">
          <div class="">商品总额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{ getCurrencyType()+ ' ' + toFixedPrice(order.total_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">运费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            <template v-if="order.warehouse_type == 1">
              运费到付
            </template>
            <template v-if="order.warehouse_type == 0">
              {{getCurrencyType()+ ' ' +  toFixedPrice(order.freight_amount) }}
            </template>
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">税费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' + toFixedPrice(order.tax_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">运费优惠：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(order.shipping_coupon_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">商品优惠券：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(order.coupon_amount)}}
          </div>
        </div>
        <!--        <div class="goods-list flexContainer flexCenter">-->
        <!--          <div class="">活动优惠：</div>-->
        <!--          <div class="address-right flexAuto flexContainer coupon-right">-->
        <!--            -{{getCurrencyType}}{{order.promotion_amount}}-->
        <!--          </div>-->
        <!--        </div>-->
        <div class="goods-list flexContainer flexCenter">
          <div class="">积分抵扣：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(order.integration_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">会员等级折扣金额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(order.member_discount_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">手续费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' + toFixedPrice(order.charge_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">实付金额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            <span class="amount-red">{{getCurrencyType()+ ' ' + toFixedPrice(order.pay_amount)}}</span>
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">订单备注：</div>
          <div class="address-right flexAuto flexContainer coupon-right " style="word-break: break-all;">
            {{order.note}}
          </div>
        </div>

      </div>

      <div class="address-container" v-if="order.warehouse_type !== 2">
        <div class="order-detail-top">
          <div class="order-detail-top-name"><span>{{order.receiver_name}}</span> {{order.receiver_phone}}</div>
          <div class="order-detail-top-address">{{order.address}}</div>
        </div>
        <div class="order-detail-bottom" v-if="order.status == 2 || order.status == 3 || order.status == 5">物流信息：{{order.delivery_company}}</div>
        <div class="cart-btn2" @click="toOrderFollow" v-if="order.status == 2 || order.status == 3 || order.status == 5">订单追踪</div>
        <!-- <div class="cart-btn2" @click="previewImg" v-if="pictureList.imgArr.length != 0">查看打包图片</div> -->
        <div class="cart-btn2" @click="handleShowPopup" v-if="pictureList.length != 0">查看打包图片</div>
        <div class="cart-btn" style="margin-top: 10px" v-if="(order.status === 3 || order.status === 5) && order.bill_type === 0 && order.warehouse_type === 1" @click="toTakeInvoice(order.id)">开发票</div>
        <div class="cart-btn" style="margin-top: 10px" v-if="(order.status === 3 || order.status === 5) && order.bill_type === 1 && order.warehouse_type === 1" @click="toSearchInvoice(order.id)">查看发票</div>
      </div>
    </div>
    <div class="cart-footer flexContainer flexCenter" v-if="order.status == 0 || order.status == 2 ||order.status === 1">

      <div class="cart-btn" v-if="order.status == 0 && order.pay_type != 3 && order.pay_type != 8 && order.pay_type != 10" @click="toPay(order)">支付</div>
      <div class="cart-btn" v-if="order.status == 0 && order.pay_type == 3 && !order.remittance_order_no"  @click="toUploadCert(order)">上传凭证</div>
      <div class="cart-btn" v-if="order.status == 0 && order.pay_type == 3 && order.remittance_order_no" @click="toUploadCert(order)">审核中</div>
      <div class="cart-btn" v-if="order.status == 0 && order.pay_type == 10" @click="toUploadCert(order)">上传支票凭证</div>
      <div class="cart-btn" v-if="order.status == 2 && order.warehouse_type !== 2 && (order.refund_status == null || order.refund_status == 3)" @click="confirmOrder">确认收货</div>
      <div class="cart-btn" v-if="order.status !== 0 && order.pay_type === 3" @click="toUploadCert(order)">查看凭证</div>
      <div class="cart-btn" v-if="order.status !== 0 && order.pay_type === 10" @click="toUploadCert(order)">查看支票凭证</div>
      <div class="cart-btn" v-if="(order.status === 1 || order.status === 2) && order.warehouse_type === 2" @click="toTakeDelivery(order.id)">线下自提</div>
    </div>
    <!--    <div class="cart-footer flexContainer flexCenter" v-if="order.status !== 0 && order.pay_type === 3">-->
    <!--      -->
    <!--    </div>-->
        <!-- <CustomerService /> -->

    <!-- 图片预览大图 -->
    <van-image-preview v-model="showPreView" :images="imgData" @change="changeIndex" closeable   ref="imgPreView">
        <template v-slot:index>第{{ preViewIndex + 1 }}页</template>
        <template v-slot:cover>
          <div class="control_row" v-if="imgData.length > 1">
            <div class="prev-box" @click="handleToPrev(preViewIndex)">
              <van-icon name="arrow-left" />
            </div>
            <div class="next-box" v-if="imgData.length > 1">
              <van-icon name="arrow" @click="handleToNext(preViewIndex)"/>
            </div>
          </div>
        </template>
    </van-image-preview>

    <!-- 快递类型选择器 -->
    <van-popup v-model="showPopup" class="kdpopup" >
        <van-list
        class="kd_list"
        >
          <van-cell title="选择快递类型" />
          <van-cell v-for="(item,i) in pictureList" :key="i" :title="item.name" :value="item.number" @click="checkKDType(item.number)"/>
        </van-list>
    </van-popup>
  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api";
import {getImgUrl} from "@/api/api.js"
import chat from "@/assets/icon/chat.png"
import {getEnum} from "@/api/shop/common";
import {getOrderDetail,confirmOrder,getWayBillInfoById, orderFollow} from "@/api/shop/order";
import {Dialog,ImagePreview} from "vant";
import {toFixed} from "@/utils/common";
import CustomerService from "@/components/customerService"
import {PayTypeEnum} from "@/enums/payTypeEnum";
export default {

  name: 'orderDetail',

  mixins: [],

  components: {
    CustomerService
  },

  props: {},

  data() {
    return {
      chat: chat,
      checked: true,
      value: 1,
      checked2: false,
      value2: 1,
      order:{},
      orderStatusEnum:[],
      // 预览图
      pictureList: [],
      imgData: [],
      preViewIndex: 0,
      showPreView: false,
      showPopup: false,
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initOrderDetail();
    this.getOrderStatusEnum();
    this.getWayBillInfo();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    back() {
      this.$router.back()
    },
    initOrderDetail(){
      var id = this.$route.params.id;
      getOrderDetail({id:id}).then(response => {
        this.order = response.body;
        console.log('order',response.body)
      });
    },
    getWayBillInfo(){
      var id = this.$route.params.id;
      let list = this.getFollowName();
      getWayBillInfoById({ id }).then(response=>{
        console.log('responseaaaa',response)
        // Object.keys()取出所有的key,如果不存在，则为空数组。
        if(Object.keys(response.body).length !== 0) {
          var data =  JSON.parse(response.body.way_bill_info[0])
          if(data) {
            for( let i = 0; i < data.length; i++) {
              if(data[i].pic) {
                let newArr = data[i].pic;
                let imgArr = []
                let name = '';
                let number = '';
                newArr.forEach(v => {
                  let url = this.getImg(v);
                  imgArr.push(url)
                })
                list.then(res => {
                    if(res[i].number.trim() == data[i].deliverySn.toString().trim()) {
                      name = res[i].name;
                      number = res[i].number;
                      this.pictureList.push({imgArr, number, name })
                    }
                })
              }
            }

          }
        }
      })
    },

    // 获取物流名称
    async getFollowName() {
      let id = this.$route.params.id;
      // orderFollow({ id: id }).then(res => {
        const res = await orderFollow({ id })
        let arr = []
        let list = res.body.kuaidi_response_list;
        for (var i = 0; i < list.length; i++) {
          if (list[i].nu && list[i].nu != null) {
            let nu = list[i].nu
            let index = nu.indexOf('：')
            let last = nu.lastIndexOf('：')
            let name = nu.substring(index + 1, last - 5)
            let number = nu.substring(last + 1)
            arr.push({ name, number })
          }

        }
        return arr
      // });
    },

    handleShowPopup() {
      if(this.pictureList.length == 1) {
        this.imgData = this.pictureList[0].imgArr
        this.showPreView = true;
      }else{
        this.showPopup = true
      }
    },

    // 选择快递类型
    checkKDType(val){
      this.imgData = this.pictureList.filter(v => v.number == val)[0].imgArr
      this.showPopup = false
      this.showPreView = true;
    },

    //预览图片
    previewImg() {
      /* ImagePreview({
        images: this.pictureList,
        closeable: true,
      }); */
      this.showPreView = true
    },
    changeIndex(index) {
      this.preViewIndex = index
    },
    // 上一张
    handleToPrev(i) {
      let len = this.imgData.length - 1;
      let index = i == 0 ? len : i - 1;
      this.preViewIndex = index;
      this.$refs.imgPreView.swipeTo(index)
    },
    // 下一张
    handleToNext(i) {
      let len = this.imgData.length - 1;
      let index = i == len ? 0 : ++i
      this.preViewIndex = index;
      this.$refs.imgPreView.swipeTo(index)
    },

    getImg(imgPath) {
      return imgPath?getImgUrl() + imgPath:null;
    },
    getOrderStatusEnum(){
      getEnum({enum_name:'orderStatusEnum'}).then(response => {
        this.orderStatusEnum = response.body.get_enum_model_list;

      });
    },
    getStatusName(status){
      for(var i = 0;i<this.orderStatusEnum.length;i++){
        if(this.orderStatusEnum[i].code === status){
          if(this.orderStatusEnum[i].code === 1 && getPlatFormType() !== "CN"){
            if(this.order.take_delivery){
              return "待提货"
            }else{
              return "已存仓"
            }
          }
          return this.orderStatusEnum[i].name;
        }
      }
      return status;
    },
    getAddressOrderEdit(){
      this.$router.push({name:"addressOrderEdit",params:{
        id:this.order.id,
          address:{
          name:this.order.receiver_name,
          city:this.order.receiver_city,
          addressDetail:this.order.receiver_detail_address,
          postalCode:this.order.receiver_post_code,
          tel:this.order.receiver_phone,
          areaCode:this.order.area_code
        }
      }})
    },
    warehouseTypeFommat(type){
      if(type === 0){
        return '保税仓';
      }else if(type === 2){
        return '海外仓';
      }else{
        return '国内仓';
      }
    },
    formatPayType(value) {
      // console.log('formatPayType', value)
      for(var i=0;i<PayTypeEnum.length;i++){
        if(value === PayTypeEnum[i].code){
          return PayTypeEnum[i].name
        }
      }
    },
    toOrderFollow(){
      this.$router.push('/orderFollow/'+this.order.id);
    },
    toPay(obj){
      this.$router.push({name:'pay',params:{type:1,warehouseType:obj.warehouse_type,orderId:obj.id}})
    },
    toUploadCert(obj){
      this.$router.push({name:"uploadRemittanceCertificateType",query:{id:obj.id,warehouseType:obj.warehouse_type}})
    },
    confirmOrder(){
      confirmOrder({id:this.order.id}).then(response => {
        Dialog.alert({
          message: "确认收货成功",
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
          window.location.reload();
        })

      });
    },

    toTakeDelivery(id){
      this.$router.push("/takeRecordList/" + id)
    },

    toTakeInvoice(id){
      this.$router.push("/takeInvoice/" + id)
    },
    toSearchInvoice(id){
      this.$router.push("/searchInvoice/" + id)
    },
    toFixedPrice(value){
      return toFixed(value)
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
  padding: 0px 15px;
  background: #fff;
  width: 100%;
  border-top-left-radius: 10px;
  border-top-right-radius: 10px;
  box-shadow: 0 0 5px #ccc;
  .cart-btn{
    margin-bottom: 10px;
  }
  .cart-btn:nth-child(1){
    margin-top: 10px;
  }
}
.cart-btn {
  width: 100%;
  height: 36px;
  line-height: 36px;
  color: #fff;
  text-align: center;
  background: #e62129;
  border-radius: 5px;
  margin: 5px;
}
.cart-btn2 {
  width: 100%;
  height: 36px;
  line-height: 36px;
  text-align: center;
  color: #333;
  border: 1px solid #cfcfcf;
  background: #fff;
  border-radius: 5px;
  margin-top: 5px;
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
  margin: -50px 15px 10px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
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
.order-detail-top{
  border-bottom: 1px solid #f4f4f4;
  margin-bottom: 10px;
  padding-bottom: 10px;
}
.order-detail-top-name{
  margin-bottom: 5px;
  span{
    margin-right: 10px;
  }
}
.order-detail-top-address{
  color: #999;
}
.editOderBtn{
  float: right;
  width: 100px;
  line-height: 30px;
  height: 30px;
  border-radius: 5px;
  margin-top: -2px;
  padding: 0px;
}
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}

.over{
  overflow : hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}


.control_row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: absolute;
  top: 50vh;
  width: 100vw;
  z-index: 10;
  transform: translate(0, -50%);
  // padding: 0 30px;

  .prev-box {
      padding: 16px 16px;
      border-radius: 50%;
      background: rgba(0,0,0,0.6);
      color: #fff;
  }

  .next-box {
      padding: 16px 16px;
      border-radius: 50%;
      background: rgba(0,0,0,0.6);
      color: #fff;

  }
  /deep/.van-icon {
    font-size: 25px!important;
  }
}

.kd_list {
  /deep/.van-cell:nth-child(1) {
    text-align: center;
  }
}


/deep/ .kdpopup {
    width: 30%!important;
    overflow: hidden;
}
@media screen and (max-width: 500px) {
  /deep/.kdpopup {
    width: 80%!important;
  }
}




</style>

