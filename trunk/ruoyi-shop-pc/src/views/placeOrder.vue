<template>
  <div class="placeOrder">
    <div class="layout" v-show="productObj">
      <div class="placeOrder_title">
        填写订单
      </div>
      <template v-if="warehouseType !== 2">
        <div class="placeOrder_title">
          选择收货地址
        </div>
        <div class="address_ul">
          <li v-for="(item,index) in receiveAddressList" :class="index == receiveAddressListSelect?'active':''" :key="item.id" @click="setReceiveAddress(item.id)" >
            <p class="p1" @click="receiveAddressListSelect=index">
              <span class="span"><b v-if="item.default_status ==1">默认地址</b>{{item.name}}</span>
              <span class="span">{{certificatePhone(item.phone_number)}}</span>
            </p>
            <p class="p2" @click="receiveAddressListSelect=index">{{item.province}} {{item.city}} {{item.region}} {{item.detail_address}}</p>
            <p class="p3">
              <span class="span1" @click="addressDefault(item.id)" v-if="item.default_status !=1">设为默认</span>
              <span class="span1">修改</span>
              <span class="span1" @click="addressDelete(item.id)">删除</span>
            </p>
            <i class="icon"></i>
          </li>
        </div>
        <el-button class="add_button" @click="go('/user/address')">+新增收货地址</el-button>
      </template>
      <template v-if="warehouseType == 2" >
        <div class="placeOrder_title">
          选择提货地区
        </div>
        <div class="area_ul" >
          <li v-for="item in takeAreas" :class="takeAreasSelect.name==item.name?'active':''" >
            <!-- <p class="p1" @click="checkTakeArea(item)">{{item.name}}</p> -->
            <p class="p1" >{{item.name}}</p>
            <p class="p2" @click="openShowMap(item.map_path)"><i></i>查看地图</p>
            <i class="icon"></i>
          </li>
        </div>
        <el-drawer
          title="提货地区"
          :visible.sync="showMap"
          :modalAppendToBody="false"
          :size="450"
          direction="rtl"
          class="showMapDrawer"
        >
          <div class="showMapDrawer_main">
            <el-image :src="takeAreasShowImg" :previewSrcList="[takeAreasShowImg]">
              <div slot="error" class="image-slot" fit="contain">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
            <p class="p1">提货点1 - 酒微仓酒文化展厅</p>
            <p class="p2">澳门黑沙环马揸度博士大马路31-55号海景豪园店铺C </p>
            <p class="p3">预约电话:+853 2843 6796</p>
            <p class="p3">传真:+853 2843 6796</p>
          </div>

        </el-drawer>

      </template>
      <template v-if="warehouseType == 0 ||(warehouseType == 1 && parseFloat(productObj.total_price) > parseFloat(domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(productObj.total_price) > parseFloat(overseasAuthOrderAmount))">
        <div class="placeOrder_title">
          实名信息
        </div>
        <p class="red">*请确认身份证信息真实有效</p>
        <div class="userVrified_ul" v-if="productObj.member_kyc_model!=null && productObj.member_kyc_model.card_number != null">
          <li class="active">
            <p class="p1">{{productObj.member_kyc_model.real_name}}</p>
            <p class="p2">{{certificateCardNumber(productObj.member_kyc_model.card_number)}}</p>
            <i class="icon"></i>
          </li>
          <!-- <li>
            <p class="p1">陈*文</p>
            <p class="p2">440402********9016</p>
            <p class="p3">
              <span class="span1">设为默认</span>
              <span class="span1">修改</span>
              <span class="span1">删除</span>
            </p>
            <i class="icon"></i>
          </li> -->
        </div>
        <el-button class="add_button" v-else @click="go('/user/verified')">+添加实名认证</el-button>
      </template>
      <div class="placeOrder_title">
        商品信息
      </div>
      <div class="cart_list" v-if="productObj">
        <div class="cart_li">
          <div class="cart_div">商品信息</div>
          <div class="cart_div">单价（{{getCurrency()}}）</div>
          <div class="cart_div">数量</div>
          <div class="cart_div">金额（{{getCurrency()}}）</div>
        </div>
        <div class="cart_h1">
          <template v-if="warehouseType==0">保税仓</template>
          <template v-if="warehouseType==1">国内仓</template>
          <template v-if="warehouseType==2">海外仓</template>
          发货
        </div>
        <div class="cart_li" v-for="(item) in productObj.product_model_list" :key="item.id">
          <div class="cart_div cart_info">
            <el-image :src="item.product_pic | getImg" class="shop_img">
              <div slot="error" class="image-slot">
                <img src="~@/assets/icons/noPicture.png" alt="" >
              </div>
            </el-image>
            <p class="p1">{{item.product_name}} <br>
              <!-- 750毫升<br> -->
              <!-- <span class="span1">包税</span> -->
            </p>
          </div>
          <div class="cart_div">{{item.price}}</div>
          <div class="cart_div">
            {{item.quantity}}
          </div>
          <div class="cart_div">
            {{totalPrice(item.price,item.quantity)}}<br>
            <!-- <span class="span3">预估税费：￥13.95</span> -->
          </div>

        </div>
      </div>

      <div class="placeOrder_title">
        使用优惠/礼品卡/抵用
      </div>
      <div class="placeOrder_coupon">
        <span class="span">运费优惠券({{freightCoupon && freightCoupon.length}})</span>
        <el-select v-model="params.coupon1" placeholder="请选择" @change="setCoupon(1)">
          <el-option label="不使用优惠券" :value="-1">
            不使用优惠券
          </el-option>
          <el-option v-for="item in freightCoupon" :label="`${item.name}(${item.amount}${getCurrency()})`" :value="item.member_coupon_id" :key="item.member_coupon_id" :disabled="item.disabled">
            <span >{{ item.name }} {{item.amount}}{{getCurrency()}}</span>
            <span class="select_span2" >{{ item.start_time | formatDate}} - {{item.end_time|formatDate}}</span>
          </el-option>
        </el-select>
        <span class="span">金额优惠券({{amountCoupon && amountCoupon.length}})</span>
        <el-select v-model="params.coupon2" placeholder="请选择" @change="setCoupon(2)">
          <el-option label="不使用优惠券" :value="-1">
            不使用优惠券
          </el-option>
          <el-option v-for="item in amountCoupon"  :label="`${item.name}(${item.amount}${getCurrency()})`" :value="item.member_coupon_id" :key="item.member_coupon_id" :disabled="item.disabled">
            <span >{{ item.name }} {{item.amount}}{{getCurrency()}}</span>
            <span class="select_span2" >({{ item.start_time | formatDate}} - {{item.end_time | formatDate}})</span>
          </el-option>
        </el-select>
        <div class="remarks" v-if="productObj">
          <span>备注</span><el-input v-model="productObj.note" @change="setOrderNote" placeholder="请输入保价、指定物流，打木架、发货人资料更改与否等详细信息"></el-input>
        </div>
        <div class="integral" v-if="productObj && productObj.integration>=0">
          可用 {{productObj.integration}} 积分抵用 {{productObj.integration_price}} {{getCurrency()}}（每次最少兑换积分：{{this.useUnit}}）
          <el-switch v-model="productObj.is_integration" :active-value="1" :inactive-value="0" @change="setIntegral" :disabled="productObj.integration == 0 || productObj.total_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount < productObj.integration_price || productObj.integration< useUnit">
          </el-switch>
        </div>
      </div>
      <p class="red">
        *温馨提示：未成年人禁止购买酒类商品。
      </p>
      <div class="placeOrder_info">
        <p class="p1">
          商品总额：
          <span class="span">{{getCurrency()}}{{productObj.total_price}}</span>
        </p>
        <p class="p1">
          运费：
          <span class="span">{{getCurrency()}}{{productObj.ship_price}}</span>
        </p>
        <p class="p1">
          税费：
          <span class="span">{{getCurrency()}}{{productObj.tax}}</span>
        </p>
        <p class="p1">
          金额优惠券：
          <span class="span">-{{getCurrency()}}{{productObj.coupon_price}}</span>
        </p>
        <p class="p1">
          运费优惠券：
          <span class="span">-{{getCurrency()}}{{productObj.ship_coupon_price}}</span>
        </p>
        <p class="p1">
          积分抵扣：
          <span class="span" v-if="productObj.is_integration">-{{getCurrency()}}{{productObj.integration_price || 0}}</span>
          <span class="span" v-else>-{{getCurrency()}}0</span>
        </p>
        <p class="p1">
          会员等级折扣金额：
          <span class="span">-{{getCurrency()}}{{productObj.member_discount_amount}}</span>
        </p>
        <p class="p1">
          实付金额：
          <!-- <span class="span red">{{getCurrency()}}{{productObj.pay_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount}}</span> -->
          <span class="span red">{{getCurrency()}}{{sumAmount}}</span>
        </p>
        <p class="p2" v-if="warehouseType != 2">寄送至：
          <template v-if="receiveAddressList.length && receiveAddressListSelect!=null && receiveAddressListSelect>=0">
            {{receiveAddressList[receiveAddressListSelect].province}}
            {{receiveAddressList[receiveAddressListSelect].city}}
            {{receiveAddressList[receiveAddressListSelect].region}}
            {{receiveAddressList[receiveAddressListSelect].detail_address}}
          </template>
          <span style="margin-left:20px">
            收货人：
            <template v-if="receiveAddressList.length && receiveAddressListSelect!=null && receiveAddressListSelect>=0">
              {{receiveAddressList[receiveAddressListSelect].name}}
              {{certificatePhone(receiveAddressList[receiveAddressListSelect].phone_number)}}
            </template>
          </span>
        </p>
        <el-button type="primary" @click="pay">提交订单</el-button>
      </div>
    </div>
  </div>

</template>

<script>
import { placeOrder,setIntegral,checkWarehouseInventory,setOrderNote } from "@/api/shop/placeOrder"
import { getReceiveAddressList, getReceiveAddress ,modifyReceiveAddressDefaultSetting,deleteReceiveAddress } from "@/api/shop/address"
import {selectCoupon} from "@/api/shop/coupon";
import {checkTakeArea} from "@/api/shop/takeDelivery";
import {getCartIdsCookie  ,removeCartIdsCookie} from '@/utils/auth';
import {formatDate} from '@/utils/date';
import Big from "big.js";
import { getImgUrl,getShopType,getCurrency } from "@/api/api"
import { mapState, mapActions, store } from "vuex";
import {getUseUnit} from "@/api/shop/integral";

export default {
  name: 'placeOrder',
  props: [],
  components: {
  },
  computed: {
    sumAmount(){
      var amout = new Big(this.productObj.pay_price || 0).minus(this.productObj.ship_coupon_price || 0).minus(this.productObj.coupon_price|| 0).minus(this.productObj.member_discount_amount || 0)
      return `${amout}`
    }
  },
  filters:{
    formatDate(time) {
      time = time * 1000
      let date = new Date(time)
      return formatDate(date, 'yyyy/MM/dd')
    }
  },
  data() {
    return {
      productObj:{},
      warehouseType:null,
      domesticAuthOrderAmount:'',
      overseasAuthOrderAmount:'',
      // columns:[],
      receiveAddressList:[],
      receiveAddressListSelect:null,
      totalNum:0,
      params:{
        coupon1:-1,
        coupon2:-1,
      },
      freightCoupon:[],
      amountCoupon:[],
      takeAreas:[],
      takeAreasSelect:{
        name:null,
        mapImg:null
      },
      takeAreasShowImg:null,
      showMap:false,
      useUnit:0,
      integrationType: 0,
    }
  },
  async mounted() {
    this.init()
  },

  created() {
    this.getUseUnit()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),

    getUseUnit(){
      const params = {
        'type': this.integrationType,
      };
      getUseUnit(params).then(response => {
        console.log('response',response)
        this.useUnit = response.body.use_unit
      })
    },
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
      await this.initPlaceOrder()
      this.getReceiveAddressList()
      this.getCoupon()
      // this.setAddress();
      // this.setVerified();
      this.sumNum();
      let warehouseType = this.warehouseType
      if(warehouseType == 0 ||(warehouseType == 1 && parseFloat(this.productObj.total_price) > parseFloat(this.domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(this.productObj.total_price) > parseFloat(this.overseasAuthOrderAmount))){
        let memberKycModel = this.productObj.member_kyc_model;
        if(memberKycModel == null || memberKycModel.card_number == null){
          this.$confirm('请先实名认证', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            this.go('/user/verified')
          }).catch(() => {
            // if(this.fromUrl.indexOf("productDetail") != -1){
            this.$router.back()
            // }else{
            // this.$router.push("cart")
            // }
          });
        }
      }

    },
    async initPlaceOrder(){
      var ids = getCartIdsCookie();
      if(this.$route.params.type != 1){
        ids = null;
      }
      this.loadingOpen();
      const params = {
        cart_item_ids:ids,
      };
      var response = await placeOrder(params)
      this.loadingStop();
      if (response.head.code =='00') {
        this.productObj = response.body.place_order_model;
        this.warehouseType = this.productObj.product_model_list[0].warehouse_type;
        this.domesticAuthOrderAmount = response.body.domestic_auth_order_amount;
        this.overseasAuthOrderAmount = response.body.overseas_auth_order_amount;
        this.takeAreas = response.body.take_areas
        this.takeAreasSelect.name = response.body.place_order_model.take_area;
        this.takeAreasSelect.mapImg = response.body.place_order_model.map_path;
      }else {
        this.go('/cart')
      }
    },
    async getReceiveAddressList(){
      this.loadingOpen();
      const params = {
      };
      var response = await getReceiveAddressList(params)
      this.loadingStop();
      if (response.head.code == '00') {
        var receiveAddressListSelect = null
        var list = response.body.member_receive_address_model_list
        var address = this.productObj.member_address_model
        for(let i in list){
          if(address){
            if(address.member_receive_address_id == list[i].id){
              receiveAddressListSelect = i;
              break;
            }
          }else {
            if(response.body.member_receive_address_model_list[i].default_status == 1){
              receiveAddressListSelect = i;
              this.setReceiveAddress(list[i].id)
            }
          }
        }
        this.receiveAddressList = list
        this.receiveAddressListSelect = receiveAddressListSelect
      }
    },
    async addressDefault(id){
      this.loadingOpen();
      const params = {
        id:id,
        default_status:1
      };
      var response = await modifyReceiveAddressDefaultSetting(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.getReceiveAddressList()
      }
    },
    async addressDelete(id){
      this.loadingOpen();
      const params = {
        id:id,
      };
      var response = await deleteReceiveAddress(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.getReceiveAddressList()
      }
    },
    async setCoupon(type){
      var id = null
      if(type == 1){
        id = this.params.coupon1
      }else if(type == 2){
        id = this.params.coupon2
      }
      const params = {
        id:id,
        type:type
      };
      this.loadingOpen();
      var response = await selectCoupon(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productObj = response.body.place_order_model;
      }
    },
    async setOrderNote(){
      const params = {
        note:this.productObj.note,
      };
      this.loadingOpen();
      var response = await setOrderNote(params)
      this.loadingStop();
      if (response.head.code == '00') {
      }
    },
    async setIntegral(){
      const params = {
        is_integration:this.productObj.is_integration?1:0,
      };
      this.loadingOpen();
      var response = await setIntegral(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productObj = response.body.place_order_model;
      }
    },
    async setReceiveAddress(id){
      const params = {
        id:id,
      };
      this.loadingOpen();
      var response = await getReceiveAddress(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productObj = response.body.place_order_model;
      }
    },
    sumNum(){
      var total = 0;
      for(let i of this.productObj.product_model_list){
        total+=i.quantity
      }
      this.totalNum = total;
    },
    getCoupon(){
      var freightCoupon = []
      var amountCoupon = []
      for(let i of this.productObj.member_coupon_list){
        this.getCouponFormat(i)
        i.disabled = false
        if(i.type == 1){
          freightCoupon.push(i)
        }else{
          amountCoupon.push(i)
        }
      }
      for(let i of this.productObj.member_coupon_disabled_list){
        this.getCouponFormat(i)
        i.disabled = true
        if(i.type == 1){
          freightCoupon.push(i)
        }else{
          amountCoupon.push(i)
        }
      }
      this.params.coupon1 = Number(this.productObj.member_ship_coupon_model.member_coupon_id||-1)
      this.params.coupon2 = Number(this.productObj.member_coupon_model.member_coupon_id||-1)
      this.freightCoupon = freightCoupon
      this.amountCoupon = amountCoupon
    },
    getCouponFormat(i){
      if(i.type == 0){
        if(i.discount_type == 0){
          i.condition = "满" + i.min_point + this.getShopCurrencyName() + "可用";
          i.unitDesc = this.getShopCurrencyName()
        }else if(i.discount_type == 1){
          i.condition = "满" + i.min_point + "件可用";
          i.unitDesc = "折"
        }else{
          i.condition = "满" + i.min_point + this.getShopCurrencyName() + "可用";
          i.unitDesc = "折"
        }
        if(i.use_type == 0){
          i.description = "全场优惠券"
        }else{
          i.description = "仅" + i.limited_name + "可用"
        }
      }else{
        i.condition = "运费优惠券";
        i.unitDesc = this.getShopCurrencyName();
      }
    },
    async pay(){
      if(!this.checkSubmit()){
        return false;
      }
      //清除cookie中所存的商品id
      removeCartIdsCookie();
      this.loadingOpen();
      const params = {
      };
      var response = await checkWarehouseInventory(params)
      this.loadingStop();

      const code = response.head.code;
      if (code === "00") {
        let message = "";
        if (this.warehouseType === 1) {
          message = "由于商品的特殊性，在商品签收后不可申请退款";
        } else if (this.warehouseType === 2) {
          message = "由于商品的特殊性，在商品提取后不可申请退款";
        }
        if (this.warehouseType !== 0) {
          this.$alert(message, '提示', {
            confirmButtonText: '确定',
            callback: action => {
              this.$router.push({name: 'Pay', params: {type: 1},query:{warehouseType: this.warehouseType}})
            }
          });
        } else {
          this.$router.push({name: 'Pay', params: {type: 1},query:{warehouseType: this.warehouseType}})
        }

      } else {
        this.$alert(response.head.message, '提示', {
          confirmButtonText: '确定',
          callback: action => {
          }
        });
      }

    },
    checkSubmit(){
      var re =  true;
      //验证收货地址
      let memberAddressModel = this.productObj.member_address_model;
      if (this.warehouseType !== 2) {
        if (memberAddressModel == null || memberAddressModel.member_receive_address_id == null) {
          this.$alert('请选择收货地址', '提示', {
            confirmButtonText: '确定',
            callback: action => {
            }
          });
          re = false;
        }
      }
      //验证实名认证信息
      let warehouseType = this.warehouseType;
      if(warehouseType == 0 ||(warehouseType == 1 && parseFloat(this.productObj.total_price) > parseFloat(this.domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(this.productObj.total_price) > parseFloat(this.overseasAuthOrderAmount))){
        let memberKycModel = this.productObj.member_kyc_model;
        if(memberKycModel == null || memberKycModel.card_number == null){
          this.$alert('请添加实名认证信息', '提示', {
            confirmButtonText: '确定',
            callback: action => {
            }
          });
          re =false;
        }
      }
      if(this.productObj.take_area == null && warehouseType === 2){
        this.$alert('请选择提货地址', '提示', {
          confirmButtonText: '确定',
          callback: action => {
          }
        });
        re =false;
      }
      var productObj = this.productObj;
      if(productObj.pay_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount <= 0){
        this.$alert('订单金额错误，请联系客服', '提示', {
          confirmButtonText: '确定',
          callback: action => {
          }
        });
        re =false;
      }

      if(getCurrency().trim()=='CNY') {
        if(this.productObj.note == "undefined" || this.productObj.note == null || this.productObj.note =="") {
          this.$alert('请填写备注！', '提示', {
            confirmButtonText: '确定',
            callback: action => {
            }
          });
          re =false;
        }
      }

      return re;
    },
    async checkTakeArea(item){
      let name = item.name
      const params = {
        area:name,
      };
      this.loadingOpen();
      var response = await checkTakeArea(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.productObj.take_area = name;
        this.productObj = response.data.body.place_order_model;
        this.takeAreasSelect.name = this.productObj.take_area
        this.takeAreasSelect.mapImg = this.productObj.map_path
      }
    },
    openShowMap(img){
      this.showMap = true
      this.takeAreasShowImg = getImgUrl() + img
    },
    getShopCurrencyName() {
      if (getShopType() === "HK") {
        return "HKD";
      } else {
        return "元"
      }
    },
    certificatePhone(str){
      if(str && str != null){
        return str.replace(/^(.{3})(?:\w+)(.{4})$/, "\$1****\$2");
      }
    },
    certificateCardNumber(str){
      if(str && str != null){
        return str.replace(/^(.{7})(?:\w+)(.{4})$/, "\$1****\$2");
      }
    },
    totalPrice(price,number){
      return `${new Big(price||0).times(number)}`
    },
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.placeOrder{
  background: #fff;
  padding: 40px 0;
  min-height: 500px;
  .address_ul{
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    grid-row-gap: 10px;
    grid-column-gap: 10px;
    margin-bottom: 15px;
    li{
      border: 1px solid #ddd;
      border-top-width:7px;
      position: relative;
      cursor: pointer;
      .p1{
        border-bottom: 1px solid #ddd;
        font-size:14px ;
        color: #000;
        padding: 10px 15px;
        display: flex;
        justify-content:space-between;
        .span{
          b{
            background: $redColor;
            font-size: 12px;
            color: #fff;
            border-radius: 15px;
            padding: 2px 10px;
            font-weight: normal;
            margin-right: 5px;
          }
        }
      }
      .p2{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
        line-height: 20px;
      }
      .p3{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
        .span1{
          color: #666;
          display: inline-block;
          margin-right: 10px;
          cursor: pointer;

        }
      }
      .icon{
        display: none;
        position:absolute;
        width: 15px;
        height: 15px;
        bottom: 0px;
        right: 1px;
        z-index: 1;
        background: url(~@/assets/icons/icon_success_white.png);
        background-repeat: no-repeat;
        background-size: contain;
      }

    }
    li.active{
      border-color: $redColor;
      border-width: 2px;
      border-top-width: 7px;
      .icon{
        display: block;
      }
    }
    li.active:after{
      content: " ";
      position:absolute;
      width: 0;
      height: 0;
      border-bottom: 30px solid red;
      border-left: 30px solid transparent;
      right: 0px;
      bottom: 0px;
      z-index: 0;
    }
  }
  .userVrified_ul{
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    grid-row-gap: 10px;
    grid-column-gap: 10px;
    margin-bottom: 20px;
    li{
      border: 1px solid #ddd;
      border-top-width:7px;
      position: relative;
      .p1{
        border-bottom: 1px solid #ddd;
        font-size:14px ;
        color: #000;
        padding: 10px 15px;
      }
      .p2{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
      }
      .p3{
        padding: 10px 15px;
        font-size:14px ;
        color: #000;
        .span1{
          color: #666;
          display: inline-block;
          margin-right: 10px;
          cursor: pointer;
        }
      }
      .icon{
        display: none;
        position:absolute;
        width: 15px;
        height: 15px;
        bottom: 0px;
        right: 1px;
        z-index: 1;
        background: url(~@/assets/icons/icon_success_white.png);
        background-repeat: no-repeat;
        background-size: contain;
      }

    }
    li.active{
      border-color: $redColor;
      border-width: 2px;
      border-top-width: 7px;
      .icon{
        display: block;
      }
    }
    li.active:after{
      content: " ";
      position:absolute;
      width: 0;
      height: 0;
      border-bottom: 30px solid red;
      border-left: 30px solid transparent;
      right: 0px;
      bottom: 0px;
      z-index: 0;
    }
  }
  .area_ul{
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    grid-row-gap: 10px;
    grid-column-gap: 10px;
    margin-bottom: 20px;
    li{
      border: 1px solid #ddd;
      border-top-width:7px;
      position: relative;
      .p1{
        border-bottom: 1px solid #ddd;
        font-size:14px ;
        color: #000;
        padding: 10px 15px;
        // cursor: pointer
      }
      .p2{
        padding: 10px 15px;
        font-size:14px ;
        color: $redColor;
        cursor: pointer;
        i{
          display: inline-block;
          width: 20px;
          height: 20px;
          background: url(~@/assets/icons/icon_mappic.png);
          background-repeat: no-repeat;
          background-size: contain;
          vertical-align: middle;
          margin-top: -2px;
          margin-right: 5px;
        }
      }
      .icon{
        display: none;
        position:absolute;
        width: 15px;
        height: 15px;
        bottom: 0px;
        right: 1px;
        z-index: 1;
        background: url(~@/assets/icons/icon_success_white.png);
        background-repeat: no-repeat;
        background-size: contain;
      }

    }
    li.active{
      border-color: $redColor;
      border-width: 2px;
      border-top-width: 7px;
      .icon{
        display: block;
      }
    }
    li.active:after{
      content: " ";
      position:absolute;
      width: 0;
      height: 0;
      border-bottom: 30px solid red;
      border-left: 30px solid transparent;
      right: 0px;
      bottom: 0px;
      z-index: 0;
    }
  }
  .cart_list{
    .cart_li{
      display: flex;
      border: 1px solid #ddd;
      align-items: center;
      margin-bottom: 15px;
      padding: 5px 0;
      font-size: 15px;
      color: #000;
      .cart_div{
        text-align: center;
        padding: 5px;
        line-height: 20px;
        .shop_img{
          width: 70px;
          height: 70px;
          border: 1px solid #ddd;
          margin-right: 10px;
          img{
            width: 100%;
            height: 100%;
            object-fit: contain;
            object-position: center center;
            display: block;
          }
        }
        .span1{
          color: $redColor;
          font-size: 14px;
        }
        .span2{
          color: #666;
          font-size: 14px;
          cursor: pointer;
        }
        .span3{
          color: #999;
          font-size: 14px;
        }
        .span4{
          color: #666;
          font-size: 14px;
        }
      }
      .cart_div:nth-child(1){
        flex:1;
        text-align: left;
      }
      .cart_div:nth-child(2){
        width:180px
      }
      .cart_div:nth-child(3){
        width:180px
      }
      .cart_div:nth-child(4){
        width:180px
      }
    }
    .cart_li:nth-child(1){
      color: #999;
      .cart_div:nth-child(1){
        text-align: center;
      }
    }
    .cart_info{
      display: flex;
      align-items: center;
      img{
        // margin-right: 10px;
        // margin-left: 10px;
      }
    }
    .cart_h1{
      margin-bottom: 15px;
      color: #000;
      font-size: 15px;
    }
  }
  .placeOrder_title{
    font-size: 24px;
    color: #000;
    margin-bottom: 20px;
    margin-top: 30px;

  }
  .red{
    color: $redColor;
    margin-bottom: 10px;
  }
  .placeOrder_title:nth-child(1){
    margin-top: 0px;
  }
  .add_button{
    margin-bottom: 30px;
  }
  .add_button:hover{
    border-color: $redColor;
    color: $redColor;
    background-color: #ffdfdf;
  }
  .placeOrder_coupon{
    border: 1px solid #ddd;
    padding: 30px;
    margin-bottom: 20px;

    .el-select{
      margin-left: 10px;
      margin-right: 30px;
    }
    .integral{
      margin-top: 15px;
      .el-switch{
        margin-left: 10px;
      }
    }
    .remarks{
      margin-top: 15px;
      display: flex;
      align-content: center;
      span{
        margin-right: 10px;
        display: flex;
        align-items: center;
      }
      .el-input{
        width: 585px;
      }
    }
  }
  .placeOrder_info{
    margin-top: 40px;
    text-align: right;
    .p1{
      font-size: 14px;
      color: #000;
      margin-bottom: 15px;
      .span{
        width: 170px;
        display: inline-block;
      }
      .red{
        font-size:22px ;
        color:$redColor;
      }
    }
    .p2{
      color: #999;
      font-size: 14px;
      margin-bottom: 20px;
    }
    .el-button{
      padding: 15px 40px;
      font-size: 15px;
    }
  }

}
.select_span2::v-deep{
  font-size: 12px;
  margin-left: 10px;
}
.showMapDrawer_main{
  padding:20px;
  .p1{
    margin-top:20px;
    font-size: 17px;
    color: #000;
    margin-bottom: 5px;
  }
  .p2{
    font-size: 14px;
    color: #777;
    margin-bottom: 10px;
  }
  .p3{
    font-size: 14px;
    color: #777;
  }
}
</style>
