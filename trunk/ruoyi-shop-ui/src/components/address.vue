<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="收货地址"
      left-text="" left-arrow @click-left="back"
    >
    </van-nav-bar>
    <div class="order-container">

      <template v-for="(obj, index) in addressList.member_receive_address_model_list">
        <div class="address-container">
          <div class="order-detail-top">
            <div class="order-detail-top-name"><span>{{obj.name}}</span> {{obj.phone_number}}</div>
            <div class="order-detail-top-address">{{obj.province}}{{obj.city}}{{obj.region}}{{obj.detail_address}}</div>
          </div>
          <div class="order-detail-bottom flexContainer flexBetween">
            <div>
              <van-radio-group v-model="obj.default_status">
                <van-radio :name=1 @click="setDefault(obj)">设为默认</van-radio>
              </van-radio-group>
            </div>
            <div class="flexContainer address-handle">
              <div class="flexContainer flexCenter address-handle-btn"><img
                src="../assets/icon/icon_edit.png"
                alt=""
                @click="toAddressEdit(obj)"
              >编辑</div>
              <div class="flexContainer flexCenter address-handle-btn"><img
                src="../assets/icon/icon_del.png"
                alt=""
                @click="deleteAdress(obj)"
              >删除</div>
            </div>
          </div>
        </div>
      </template>

    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="address">+添加新地址</div>
    </div>
  </div>
</template>

<script>
import { getReceiveAddressList,modifyReceiveAddressDefaultSetting,deleteReceiveAddress } from "@/api/shop/address"
import {Dialog} from "vant";
import {getCurrency} from "@/api/api"

export default {

  name: 'address',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      radio: '1',
      addressList:[]
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initAddressList();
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
      this.$router.push("setting")
    },
    address() {
      this.$router.push({name:'addressEdit'})
    },
    initAddressList(){
      getReceiveAddressList().then(response => {
        console.log("getReceiveAddressList::",response)
        this.addressList = response.body;
      });
    },
    setDefault(obj){
      var params = {id:obj.id,default_status:obj.default_status};
      modifyReceiveAddressDefaultSetting(params).then(response => {
        if(response.head.code == '00'){
          this.initAddressList();
        }
      });
    },
    deleteAdress(obj){
      var params = {id:obj.id};
      Dialog.confirm({
        message: "确定删除？",
        confirmButtonText:"确定",
        confirmButtonColor:"#000"
      }).then(() => {
        deleteReceiveAddress(params).then(response => {
          if(response.head.code == '00'){
            this.initAddressList();
          }
        });
      })
    },
    toAddressEdit(obj){
      this.$router.push({name:'addressEdit',params:{id:obj.id}})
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

