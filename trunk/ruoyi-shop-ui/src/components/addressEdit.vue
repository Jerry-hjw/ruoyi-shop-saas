<template>
  <div class="allContainer">
    <template v-if="isEdit">
      <van-nav-bar
        class="header"
        title="编辑收货地址"
        left-text="" left-arrow @click-left="back"
      />
    </template>
    <template v-else>
      <van-nav-bar
        class="header"
        title="添加收货地址"
        left-text="" left-arrow @click-left="back"
      />
    </template>
    <div class="order-container">

      <van-address-edit
        :address-info=receiveAddress
        :area-list="areaList"
        show-set-default
        show-search-result
        show-postal
        :search-result="searchResult"
        :area-columns-placeholder="['请选择', '请选择', '请选择']"
        @save="onSave"
      />
<!--      <van-loading size="24px" vertical v-if="loading" style="position: fixed;top: 40%;left: 50%">加载中...</van-loading>-->
<!--      <van-overlay :show="loading"></van-overlay>-->
    </div>
  </div>
</template>

<script>
import { areaList } from '@vant/area-data';
import {addReceiveAddress, getReceiveAddressEdit, modifyReceiveAddress} from "@/api/shop/address"
import {getCurrency} from "@/api/api"
import store from '@/store/store';
import {mapState} from 'vuex'

export default {

  name: 'addressEdit',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      canSave: true,
      radio: '1',
      ////判断是否是在提交订单时添加货编辑地址
      type:0,
      searchResult: [],
      areaList:areaList,
      isEdit:false,
      id:null,
      receiveAddress:{}
    }
  },


  watch: {},

  created() {
    this.initAddress();
  },

  mounted() {
  },

  destroyed() {
  },

  computed: {
    ...mapState(['loading'])
  },
  methods: {

     getCurrencyType(){
        return getCurrency();
      },
    back() {
      this.$router.back()
    },
    address() {
      this.$router.push('/addressEdit')
    },
    initAddress(){
      this.type = this.$route.params.type;
      this.id = this.$route.params.id;
      if(this.id && this.id != null){
        this.isEdit = true;
        getReceiveAddressEdit({id:this.id}).then(response => {
          console.log("getReceiveAddressEdit::",response)
          this.receiveAddress = response.body;
          let address = {
            name:this.receiveAddress.name,
            tel:this.receiveAddress.phone_number,
            postalCode:this.receiveAddress.post_code,
            province:this.receiveAddress.province,
            city:this.receiveAddress.city,
            county:this.receiveAddress.region,
            addressDetail:this.receiveAddress.detail_address,
            areaCode:this.receiveAddress.area_code,
          };
          if(this.receiveAddress.default_status == 0){
            address.isDefault = false
          }else{
            address.isDefault = true
          }
          console.log("address:::",address)
          this.receiveAddress = address;
        });
      }
    },
    onSave(obj) {

      if (!this.canSave){
        return false;
      }
      // console.log("this.$store.state:" + JSON.stringify(this.$store.state));
      // store.commit('loadingOpenM')
      this.canSave = false;
      var params = {};
      params.name = obj.name;
      params.phone_number = obj.tel;
      if(obj.isDefault){
        params.default_status = 1;
      }else{
        params.default_status = 0;
      }
      params.post_code = obj.postalCode;
      params.province = obj.province;
      params.city = obj.city;
      params.region = obj.county;
      params.detail_address = obj.addressDetail;
      params.area_code = obj.areaCode;
      if(this.isEdit){
        params.id = this.id;
        modifyReceiveAddress(params).then(response => {
          this.toAddress();
          this.canSave = true;
        });
      }else{
        addReceiveAddress(params).then(response => {
          this.toAddress();
          this.canSave = true;
        });
      }
    },
    toAddress(){
      if(this.type === 1){
        this.$router.push('addressPay');
      }else{
        this.$router.push('address');
      }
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
  margin: 3px;
}
.address-container {
  background: #fff;
  border-radius: 10px;
  padding: 10px;
  margin-bottom: 15px;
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

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}

.loading {
  position: fixed;
  z-index: 9999;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>

