<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="收货地址"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">

      <van-address-edit
        :address-info=receiveAddress
        :area-list="areaListCurrent"
        show-search-result
        show-postal
        :search-result="searchResult"
        @save="onSave"
      />

    </div>
  </div>
</template>

<script>
import { areaList } from '@vant/area-data';
import {updateOrder} from "@/api/shop/order"
import {getCurrency} from "@/api/api"

export default {

  name: 'addressOrderEdit',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      radio: '1',
      ////判断是否是在提交订单时添加货编辑地址
      type:0,
      searchResult: [],
      areaList:areaList,
      isEdit:false,
      id:null,
      receiveAddress:{},
      areaListCurrent:{},
      province_list:{},
      city_list:{},
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initAddress();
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
    address() {
      this.$router.push('/addressEdit')
    },
    initAddress(){
      this.id = this.$route.params.id;
      console.log("id:",this.id)
      if(this.id && this.id != null){
        console.log("this.$route.params.address:",this.$route.params.address)
        this.receiveAddress = this.$route.params.address;
        this.initArea();
      }
    },
    initArea(){
      let code = this.receiveAddress.areaCode;
      var pCode = code.substring(0,2);
      this.setArea(pCode,this.areaList.province_list)
      var cCode = code.substring(0,4);
      this.setArea(cCode,this.areaList.city_list);
      this.areaListCurrent = {
        province_list:this.province_list,
        city_list:this.city_list,
        county_list:this.areaList.county_list
      }
    },
    setArea(code){
      if(code.length == 2){
        code = code + '0000'
        let list = this.getCode(code,this.areaList.province_list)
        this.province_list[list.key] = list.name;
      }else if(code.length == 4){
        code = code + '00'
        let list = this.getCode(code,this.areaList.city_list)
        this.city_list[list.key] = list.name;
      }
    },
    getCode(code,obj){
      for(let key in obj){
        console.log("key:",key)
        if(code === key){
          return {key:key,name:obj[key]}
        }
      }
    },
    onSave(obj) {
      console.log(obj)
      var params = {};
      params.name = obj.name;
      params.phone_number = obj.tel;
      if(obj.isDefault){
        params.default_status = 1;
      }
      params.post_code = obj.postalCode;
      params.province = obj.province;
      params.city = obj.city;
      params.region = obj.county;
      params.detail_address = obj.addressDetail;
      params.area_code = obj.areaCode;
      params.id = this.id;
      updateOrder(params).then(response => {
        this.$router.back();
      });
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
</style>

