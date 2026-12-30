<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="银行卡管理"
      left-text="" left-arrow @click-left="back"
    >
    </van-nav-bar>
    <div class="order-container">
      <div style="margin: 0 0 7px">
        <span style="color: #f5575e;margin-left: 12px">*如实名认证信息错误，请解绑所有银行卡后再更改实名认证信息。如绑定银行卡超出限额，请增加绑定同名银行卡。</span>
      </div>
      <template v-for="(obj, index) in KYCInfoList.get_kycinfo_list">
        <div class="address-container">
          <div class="order-detail-top" @click="toUMFUmf(obj)">
            <div class="order-detail-top-name"><span>{{obj.real_name}}</span></div>
            <div class="order-detail-top-address" v-if="getPlatFormType == 'CN'">{{ certificateCardNumber(obj.bank_account) + '    ' + obj.bank_name }}</div>
            <div class="order-detail-top-address" v-else>{{ certificateCardNumber(obj.bank_account)}}</div>
          </div>
          <div class="order-detail-bottom flexContainer flexBetween">
            <div>
              <van-radio-group v-model="obj.default_selected">
                <van-radio :name=1 @click="setDefault(obj)">设为默认</van-radio>
              </van-radio-group>
            </div>
            <div class="flexContainer address-handle">
              <div class="flexContainer flexCenter address-handle-btn" @click="toVerifiedEdit(obj)"><img
                src="../assets/icon/icon_edit.png"
                alt=""
              >编辑</div>
              <div class="flexContainer flexCenter address-handle-btn" @click="deleteAdress(obj)"><img
                src="../assets/icon/icon_del.png"
                alt=""
              >解绑</div>
            </div>
          </div>
        </div>
      </template>


    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="add">+添加银行卡</div>
    </div>
  </div>
</template>

<script>
import {getCurrency, getPlatFormType} from "@/api/api";
import {deleteKYCInfo, getKYCInfoList,modifyKYCInfoDefaultSetting } from "@/api/shop/verified";
import {Dialog} from "vant";

export default {

  name: 'verifiedUmf',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      radio: '1',
      KYCInfoList:[],
      payType:null
    }
  },

  computed: {},

  watch: {},

  created() {
    console.log("payType:::::::::",this.$route.params)
    this.payType = this.$route.params.payType;
    this.initKYCInfoList();
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
    getCurrencyType(){
      return getCurrency();
    },
    back () {
      if(this.payType == 6 && this.getPlatFormType() === "CN"){
        this.$router.push({name:'UMFPay',query:{id:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else if(this.payType == 7 && this.getPlatFormType() !== "CN"){
        this.$router.push({name:'UPOPPay',query:{id:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else{
        this.$router.push("/order?type=1")
      }
    },
    add() {
      this.$router.push({name:'verifiedEdit',params:{type:2,payType:this.payType}})
    },
    initKYCInfoList(){
      getKYCInfoList().then(response => {
        console.log("getKYCInfoList::",response)
        this.KYCInfoList = response.body;
      });
    },
    deleteAdress(obj){
      var params = {id:obj.id};
      Dialog.confirm({
        message: "确定解绑此银行卡？",
        confirmButtonText:"确定",
        confirmButtonColor:"#000"
      }).then(() => {
        deleteKYCInfo(params).then(response => {
          if (response.head.code == '00') {
            this.initKYCInfoList();
          }
        });
      })
    },
    certificateCardNumber(str){
      if(str && str != null){
        return str.replace(/^(.{7})(?:\w+)(.{4})$/, "\$1****\$2");
      }
    },
    toVerifiedEdit(obj){
      this.$router.push({name:'verifiedEdit',params:{id:obj.id,type:2,payType:this.payType},query:{id:obj.id}})
    },
    toUMFUmf(obj){
      if(obj.bank_type != 0 && this.payType != 7){
        Dialog.alert({
          message: '该支付方式支持中国境内发卡行',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return ;
      }
      if(this.payType == 6 && this.getPlatFormType() === "CN"){
        this.$router.push({name:'UMFPay',query:{kycId:obj.id,id:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else if(this.payType == 7 && this.getPlatFormType() !== "CN"){
        this.$router.push({name:'UPOPPay',query:{kycId:obj.id,id:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else{
        this.$router.push("/order?type=1")
      }
    },
    setDefault(obj){
      var params = {id:obj.id,default_selected:obj.default_selected};
      modifyKYCInfoDefaultSetting(params).then(response => {
        if(response.head.code == '00'){
          this.initKYCInfoList();
        }
      });
    },
    getPlatFormType(){
      return getPlatFormType();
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
.order-detail-top {
  border-bottom: 1px solid #f4f4f4;
  margin-bottom: 10px;
  padding-bottom: 10px;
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
.address-handle{
  font-size: 12px;
  img{
    width: 17px;
    margin-right: 5px;
  }
}
.address-handle-btn{
  margin-right: 15px;
}
.order-detail-bottom{
  font-size: 12px;
}
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>

