<template>
  <div class="allContainer">
    <van-nav-bar
      v-if="invoice.bill_status == 0"
      class="header"
      title="等待开票"
      left-text="" left-arrow @click-left="back"
    />
    <van-nav-bar
      v-if="invoice.bill_status == 1"
      class="header"
      title="开票成功"
      left-text="" left-arrow @click-left="back"
    />
    <div class="bg-extend"></div>
    <div class="order-container">
      <div class="address-container">
        <div class="goods-list">
          <div class="">状态：<span class="amount-red">{{invoice.bill_status | billStatusFormat}}</span>
<!--            <van-button type="danger" class="editOderBtn" @click="getAddressOrderEdit" v-if="order.status === 0 && order.warehouse_type !== 2">修改订单信息</van-button>-->
          </div>
        </div>
        <div class="goods-list" v-if="invoice.bill_remark">
          <div class="">备注：{{invoice.bill_remark ? invoice.bill_remark : '-'}}</div>
        </div>
<!--        <div class="goods-list">-->
<!--          <div style="color: #999">如果你订单已签收，请点击确认收货，确认收货后我们会给您开具发票</div>-->
<!--          <div style="color: #999"></div>-->
<!--        </div>-->
      </div>

      <div class="address-container">
        <div class="goods-list flexContainer flexCenter">
          <div class="">发票类型</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{invoice.bill_type | billTypeFormat}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">发票内容</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            商品明细
          </div>
        </div>
<!--        <div class="goods-list flexContainer flexCenter">-->
<!--          <div class="">活动优惠：</div>-->
<!--          <div class="address-right flexAuto flexContainer coupon-right">-->
<!--            -{{getCurrency()}}{{order.promotion_amount}}-->
<!--          </div>-->
<!--        </div>-->
        <div class="goods-list flexContainer flexCenter">
          <div class="">抬头类型</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{invoice.bill_header_type}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">抬头名称</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{invoice.bill_header_content}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">申请时间</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{invoice.bill_time}}
          </div>
        </div>
      </div>
    </div>
    <div>
      <div class="cart-btn" style="margin-top: 10px" @click="toTakeInvoice(invoice.id)">{{invoice.bill_status == 0 ? '修改发票' : '查看发票'}}</div>
    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {getImgUrl} from "@/api/api.js"
import chat from "@/assets/icon/chat.png"
import {getEnum} from "@/api/shop/common";
import {getOrderDetail,confirmOrder} from "@/api/shop/order";
import { saveInvoice,editInvoice,getInvoice } from "@/api/shop/takeInvoice"
import {Dialog} from "vant";
import {PayTypeEnum} from "@/enums/payTypeEnum";

export default {

  name: 'orderDetail',

  mixins: [],

  components: {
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
      invoice: {
        id: null,
        bill_type: 1,
        bill_header_type: "个人",
        bill_header_content: null,
        bill_receiver_phone: null,
        bill_receiver_email: null,
        bill_enterprise_address: null,
        bill_enterprise_telephone:null,
        bill_deposit_bank: null,
        bill_deposit_account: null,
        bill_tax: null,
        bill_status: null,
        bill_remark:null,
        bill_time: null,
        bill_content: null
      },
    }
  },

  computed: {},

  watch: {},

  created() {
    // this.initOrderDetail();
    // this.getOrderStatusEnum();
    this.invoice.id = this.$route.params.id;
    getInvoice(this.invoice.id).then(response => {
      this.invoice = response.data.body;
    })
  },

  mounted() {
  },

  destroyed() {
  },

  filters:{
    billStatusFormat(value){
      if (value == 0){
        return '未开票';
      }else {
        return '已开票';
      }
    },
    billTypeFormat(value){
      if (value == 1){
        return '电子发票';
      }else {
        return '未开票'
      }
    }
  },
  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    toTakeInvoice(id){
      this.$router.push("/takeInvoice/" + id)
    },
    back() {
      this.$router.back()
    },
    initOrderDetail(){
      var id = this.$route.params.id;
      getOrderDetail({id:id}).then(response => {
        this.order = response.body;
        console.log("order:" + JSON.stringify(this.order));
      });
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
      console.log('formatPayType', value)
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
      this.$router.push("/uploadRemittanceCertificate/"+obj.id)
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
      this.$router.push("/takeDelivery/" + id)
    },

    toTakeInvoice(id){
      this.$router.push("/takeInvoice/" + id)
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
  border-top-left-radius: 10px;
  border-top-right-radius: 10px;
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
</style>

