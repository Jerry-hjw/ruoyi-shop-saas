<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="提交订单"
      left-text="" left-arrow @click-left="back"
    />
    <div class="bg-extend"></div>
    <div class="order-container">
      <div class="address-container">
        <template v-if="warehouseType !== 2">
          <div class="address-container-list" @click="toAddressPay()" v-if="productObj.member_address_model!=null && productObj.member_address_model.member_receive_address_id != null">
            <div class="address-title">收货信息</div>
            <div class="flexContainer flexBetween">
              <div class="address-left"><img
                src="../assets/icon/address.png"
                alt=""
              ></div>

              <div class="flexAuto address-center">
                <div>
                  <span>{{productObj.member_address_model.name}}</span> <span>{{certificatePhone(productObj.member_address_model.phone_number)}}</span>
                  <span class="init-address" v-if="productObj.member_address_model.default_status === 1">默认地址</span>
                </div>
                <div>
                  {{productObj.member_address_model.detail_address}}
                </div>
              </div>
              <div class="address-right"> <img
                src="../assets/icon/cart_right.png"
                alt=""
              ></div>
            </div>
          </div>
          <div class="address-container-list" @click="toAddressPay()" v-else>
            <div class="address-title">收货信息</div>
            <div class="flexContainer flexBetween">
              <div class="address-left"><img
                src="../assets/icon/address.png"
                alt=""
              ></div>

              <div class="flexAuto address-center">
                <div>
                  <span>请选择地址</span>
                </div>
                <div>
                </div>
              </div>
              <div class="address-right"> <img
                src="../assets/icon/cart_right.png"
                alt=""
              ></div>
            </div>
          </div>
        </template>
        <template v-if="warehouseType === 2">
          <div class="address-container-list">
            <div class="address-title flexContainer flexBetween" @click="buildQrcode">
              <div>提货地区</div>
              <div class="flexContainer flexCenter addressLook">查看地址 <img src="../assets/icon/icon_mappic.png" alt=""></div>
            </div>
            <div class="flexContainer flexBetween" @click="areaShow">
              <div class="address-left"><img
                src="../assets/icon/address.png"
                alt=""
              ></div>

              <div class="flexAuto address-center">
                <div>
                  <span>{{ text }}</span>
                </div>
                <div>
                </div>
              </div>
              <div class="address-right"> <img
                src="../assets/icon/cart_right.png"
                alt=""
              ></div>
            </div>
          </div>
        </template>
        <template v-if="warehouseType == 0 ||(warehouseType == 1 && parseFloat(productObj.total_price) > parseFloat(domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(productObj.total_price) > parseFloat(overseasAuthOrderAmount))">
        <div class="address-container-list" v-if="productObj.member_kyc_model!=null && productObj.member_kyc_model.card_number != null">
          <div class="address-title">实名认证信息</div>
          <div class="flexContainer flexBetween">
            <div class="address-left"><img
                src="../assets/icon/icon_protect_red.png"
                alt=""
              ></div>
            <div class="flexAuto address-center">
              <div>
                <span>{{productObj.member_kyc_model.real_name}}</span> <span>{{certificateCardNumber(productObj.member_kyc_model.card_number)}}</span>
              </div>
            </div>
            <div class="address-right"> <img
                src="../assets/icon/cart_right.png"
                alt=""
              ></div>
          </div>
        </div>
        <div class="address-container-list" @click="toVerifiedPay()" v-else>
          <div class="address-title">实名认证信息</div>
          <div class="flexContainer flexBetween">
            <div class="address-left"><img
              src="../assets/icon/icon_protect_red.png"
              alt=""
            ></div>
            <div class="flexAuto address-center">
              <div>
                <span>请添加身份验证</span>
              </div>
            </div>
            <div class="address-right"> <img
              src="../assets/icon/cart_right.png"
              alt=""
            ></div>
          </div>
        </div>
        </template>
      </div>
      <van-divider v-if="warehouseType == 0 ||(warehouseType == 1 && parseFloat(productObj.total_price) > parseFloat(domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(productObj.total_price) > parseFloat(overseasAuthOrderAmount))"
        :style="{ color: '#bbb',
            borderColor: '#bbb'}"
      >请确认身份证信息真实有效
      </van-divider>
      <div class="address-container">
        <template v-if="getCurrencyType().trim()!='CNY'">
          <van-field  @input="forbidInput"
            class="remark_container"
            label="备注"
            v-model="productObj.note"
            placeholder="请输入备注"
            @blur="setOrderNote"
            autosize
            type="textarea"
            maxlength="80"
          />
        </template>
        <template v-if="getCurrencyType().trim()=='CNY'">
          <van-field @input="forbidInput"
            class="remark_container"
            label="备注"
            v-model="productObj.note"
            placeholder="请输入保价、指定物流，打木架、发货人资料更改与否等详细信息"
            @blur="setOrderNote"
            autosize
            type="textarea"
            maxlength="80"
            required
          />
        </template>
        <template v-for="(obj, index) in productObj.product_model_list">
          <div class="cart-list flexContainer">

            <div class="cart-list-left">
              <img src="../assets/saleStop.png" alt="" v-if="productObj.member_address_model!=null && productObj.member_address_model.member_receive_address_id != null && obj.stock == 0">
              <img
              :src=getImgUrl(obj.product_pic)
              alt=""
              v-else
            ></div>
            <div class="flexAuto cart-list-right">
              <div class="cart-list-right-top flexContainer">
                <div class="cart-list-right-title flexAuto"> {{obj.product_name}}</div>
                <div class="cart-list-right-top-right">
                  <div class="cart-list-right-amount">{{getCurrencyType()+ ' ' + toFixedPrice(obj.price)}}</div>
                  <div class="cart-list-right-total">x{{obj.quantity}}</div>
                </div>
              </div>
              <span>{{obj.sp_data}}</span>
              <br>
              <span class="init-address">{{warehouseTypeFommat(obj.warehouse_type)}}发货</span>
            </div>
          </div>
        </template>

      </div>
      <!-- 优惠券单元格 -->
      <van-coupon-cell
        class="coupon_container"
        title="运费优惠券"
        :coupons="shipCoupons"
        :chosen-coupon="chosenShipCoupon"
        @click="showShipList = true"
        :currency="getCurrencyType()"
        v-if="productObj.ship_price && productObj.ship_price>0"
      />
      <!-- 优惠券单元格 -->
      <van-coupon-cell
        class="coupon_container"
        title="金额优惠券"
        :coupons="coupons"
        :chosen-coupon="chosenCoupon"
        @click="showList = true"
        :currency="getCurrencyType()"
      />
      <!-- 优惠券列表 -->
      <van-popup
        v-model="showShipList"
        round
        position="bottom"
        style="height: 90%; padding-top: 4px;"
      >
        <van-coupon-list
          :coupons="shipCoupons"
          :chosen-coupon="chosenShipCoupon"
          @change="onShipCouponChange"
          @exchange="onExchange"
          :show-exchange-bar='false'
          :currency="getCurrencyType()"
        />
      </van-popup>
      <!-- 优惠券列表 -->
      <van-popup
        v-model="showList"
        round
        position="bottom"
        style="height: 90%; padding-top: 4px;"
      >
        <van-coupon-list
          :coupons="coupons"
          :chosen-coupon="chosenCoupon"
          :disabled-coupons="disabledCoupons"
          @change="onCouponChange"
          @exchange="onExchange"
          :show-exchange-bar='false'
          :currency="getCurrencyType()"
        />
      </van-popup>
      <!-- 积分这里修改未积分 -->
      <van-cell :title= getTitle() class="address-integral">
        <template #default>
          <van-switch size="24px"
                      v-model="productObj.is_integration"
                      :active-value="1"
                      :inactive-value="0"
                      @change="setIntegral()"
                      v-if="productObj.integration == 0 || productObj.total_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount < productObj.integration_price || productObj.integration< useUnit"
                      disabled
          />

          <van-switch size="24px"
                      v-model="productObj.is_integration"
                      :active-value="1"
                      :inactive-value="0"
                      @change="setIntegral()"
                      v-else
          />
        </template>
      </van-cell>
      <div class="address-container">
        <div class="goods-list flexContainer flexCenter">
          <div class="">商品总额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' +  toFixedPrice(productObj.total_price) }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter" v-if="this.getPlatFormType() == 'CN'">
          <div class="">运费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            <template v-if="warehouseType == 1" >
              <span class="amount-red yunfei">运费到付</span>
            </template>
            <template v-if="warehouseType == 0">
                          {{getCurrencyType()+ ' ' +  toFixedPrice(productObj.ship_price) }}
            </template>
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter" v-if="this.getPlatFormType() == 'CN'">
          <div class="">税费：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            {{getCurrencyType()+ ' ' +  toFixedPrice(productObj.tax) }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">金额优惠券：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(productObj.coupon_price) }}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter" v-if="this.getPlatFormType() == 'CN'">
          <div class="">运费优惠券：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(productObj.ship_coupon_price) }}
          </div>
        </div>
        <!--        <div class="goods-list flexContainer flexCenter">-->
        <!--          <div class="">活动优惠：</div>-->
        <!--          <div class="address-right flexAuto flexContainer coupon-right">-->
        <!--            -{{getCurrencyType()}}0.00-->
        <!--          </div>-->
        <!--        </div>-->
        <div class="goods-list flexContainer flexCenter">
          <div class="">积分抵扣：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            <template v-if="productObj.is_integration === 1">
              -{{getCurrencyType()+ ' ' + toFixedPrice(productObj.integration_price)}}
            </template>
            <template v-else>
              -{{getCurrencyType()}} 0.00
            </template>
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">会员等级折扣金额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            -{{getCurrencyType()+ ' ' + toFixedPrice(productObj.member_discount_amount)}}
          </div>
        </div>
        <div class="goods-list flexContainer flexCenter">
          <div class="">实付金额：</div>
          <div class="address-right flexAuto flexContainer coupon-right">
            <span class="amount-red">{{getCurrencyType()+ ' ' + toFixedPrice(productObj.pay_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount) }}</span>
          </div>
        </div>
      </div>
      <!-- 备注 -->
<!--      <van-cell title="备注" class="remarks">-->
<!--        <template #default>-->
<!--          <van-field placeholder="请输入备注" v-model="productObj.note" @blur="setOrderNote"/>-->
<!--        </template>-->
<!--      </van-cell>-->

      <div class="flexContainer" style="margin-top: 5px">
        <span style="color: #000000;margin-left: 12px">温馨提示：未成年人禁止购买酒类商品。</span>
      </div>
    </div>

    <div class="cart-footer flexContainer flexCenter">
      <div class="flexAuto cart-total flexContainer">
        <div>商品总数：<span>{{totalNum}}</span><br/>实付：<span>{{getCurrencyType()+ ' ' +  toFixedPrice(productObj.pay_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount) }}</span></div>
      </div>
      <div class="cart-btn" @click="pay">提交订单</div>
    </div>
    <van-popup
      v-model="show"
      round
      position="bottom"
    >
      <van-picker
        show-toolbar
        :columns="columns"
        @cancel="show = false"
        @confirm="onConfirm"
      />
    </van-popup>

    <van-popup v-model="mapShow" round  closeable close-icon-position="top-right" class="map-container">
      <div class="block">
        <ul>
          <li>
            <div class="title">提货地区<template v-if="getPlatFormType() === 'SG'">：新加坡</template></div>
          </li>
        </ul>
        <ul>
          <li>
            <div style="text-align: center">
              <img :src="getImgUrl(map)" alt="" @click="enlarge">
            </div>
          </li>
        </ul>
        <div class="address-name">
          <!-- {{ text }} -->
          <template v-if="getPlatFormType() !== 'SG'">
            <p class="p1">提货点1 - 酒微仓酒文化展厅</p>
            <p class="p2">澳门黑沙环马揸度博士大马路31-55号海景豪园店铺C </p>
            <p class="p3">预约电话:+853 2843 6796</p>
            <p class="p3">传真:+853 2843 6796</p>
          </template>
          <template v-else >
            <p class="p4">
              <span class="label_name">提货点：</span>
              <span class="label_value">WINE MICRO STORAGE</span>
            </p>
            <p class="p4">
              <span class="label_name"></span>
              <span class="label_value">DIGITALIZETECHNOLOGY NETWORK PTE.LTD.</span>
            </p>
            <p class="p4">
              <span class="label_name">自提地址：</span>
              <span class="label_value">10 UBI CRESCENT#03-97</span>
            </p>
            <p class="p4">
              <span class="label_name"></span>
              <span class="label_value">UBI TECHPARK</span>
            </p>
            <p class="p4">
              <span class="label_name"></span>
              <span class="label_value">SINGAPORE(408564)</span>
            </p>
          </template>
        </div>
      </div>
    </van-popup>
    <van-image-preview v-model="mapImgShow" :images="mapImg" >
    </van-image-preview>
  </div>
</template>

<script>
import { placeOrder,setIntegral,checkWarehouseInventory,setOrderNote, getPayType } from "@/api/shop/placeOrder"
import chat from "@/assets/icon/chat.png"
import {getImgUrl, getCurrency, getPlatFormType} from "@/api/api";
import {getCartIdsCookie,removeCartIdsCookie} from '@/utils/auth'
import {getReceiveAddress} from "@/api/shop/address";
import {getKYCInfo} from "@/api/shop/verified";
import {checkTakeArea} from "@/api/shop/takeDelivery";
import {selectCoupon} from "@/api/shop/coupon";
import {Dialog} from "vant";
import {toFixed} from "@/utils/common";
// import {getIntegrationConfig} from "../../../ruoyi-ui/src/api/shop/integration";
import {getUseUnit} from "../api/shop/integral";

const coupon = {
  available: 1,
  condition: '无使用门槛\n最多优惠12元',
  reason: '',
  value: 150,
  name: '优惠券名称',
  startAt: 1489104000,
  endAt: 1514592000,
  valueDesc: '1.5',
  unitDesc: '元'
};


export default {

  name: 'placeOrder',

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
      chosenCoupon: -1,
      chosenShipCoupon: -1,
      coupons: [coupon],
      disabledCoupons: [coupon],
      shipCoupons: [coupon],
      shipDisabledCoupons: [coupon],
      showList: false,
      showShipList: false,
      productObj:{},
      totalNum:0,
      domesticAuthOrderAmount:null,
      overseasAuthOrderAmount:null,
      warehouseType: null,
      show: false,
      columns: [],
      text: "请选择提货地区",
      mapShow: false,
      map: "",
      fromUrl:"cart",
      mapImgShow: false,
      mapImg:[],
      remarks:null,
      useUnit:0,
      integrationType: 0,
    }
  },

  computed: {},

  watch: {
    map(val){
      this.mapImg = []
      this.mapImg.push(this.getImgUrl(val))
    }
  },

  created() {
    this.initPlaceOrder();
    this.getUseUnit()
  },

  mounted() {
  },

  destroyed() {
  },
  beforeRouteEnter(to, from, next) {
    next(vm=>{          //  这里的vm指的就是vue实例，可以用来当做this使用
      console.log("to:",to)
      console.log(from)
      vm.fromUrl = from.path;
    })
  },
  methods: {
    forbidInput(e) {
      let value = e
      //禁止输入emoji表情，兼容大部分手机
      value = value.replace(/[\uD83C|\uD83D|\uD83E][\uDC00-\uDFFF][\u200D|\uFE0F]|[\uD83C|\uD83D|\uD83E][\uDC00-\uDFFF]|[0-9|*|#]\uFE0F\u20E3|[0-9|#]\u20E3|[\u203C-\u3299]\uFE0F\u200D|[\u203C-\u3299]\uFE0F|[\u2122-\u2B55]|\u303D|[\A9|\AE]\u3030|\uA9|\uAE|\u3030/ig, '')
      value = value.replace(/\uD83C[\uDF00-\uDFFF]|\uD83D[\uDC00-\uDE4F]/g, "");
      value = value.replace(/[\uE000-\uF8FF]/g, '');
      //禁止回车换行
      value = value.replace(/<\/?.+?>/g,"");
      value = value.replace(/[\r\n]/g, "");

      this.productObj.note = value;
      //return  value
    },
     getCurrencyType(){
        return getCurrency();
      },
    back() {
      // this.$router.back()
      if(this.fromUrl.indexOf("productDetail") != -1){
        this.$router.back()
      }else{
        this.$router.push("cart")
      }
    },
    onCouponChange(index) {
      this.showList = false;
      this.chosenCoupon = index;
      if(index == -1){
        this.selectCoupon(-1,0)
      }else{
        if(this.productObj.is_integration === 0){
          this.selectCoupon(this.coupons[index].id,0)
        }else{
          this.productObj.is_integration = 0
          this.setIntegral(1,index);
        }
      }
    },
    getUseUnit(){
      const params = {
        'type': this.integrationType,
      };
      getUseUnit(params).then(response => {
        console.log('response',response)
        this.useUnit = response.data.body.use_unit
      })
    },

    onShipCouponChange(index) {
      this.showShipList = false;
      this.chosenShipCoupon = index;
      console.log("index:",index)
      if(index == -1){
        this.selectCoupon(-1,1)
      }else{
        this.selectCoupon(this.shipCoupons[index].id,1)
      }
    },
    onExchange(code) {
      this.coupons.push(coupon);
    },
    initPlaceOrder(){
      var ids = getCartIdsCookie();
      if(this.$route.params.type != 1){
        ids = null;
      }
      placeOrder({cart_item_ids:ids}).then(response => {
        this.productObj = response.body.place_order_model;
        this.warehouseType = this.productObj.product_model_list[0].warehouse_type;
        this.domesticAuthOrderAmount = response.body.domestic_auth_order_amount;
        this.overseasAuthOrderAmount = response.body.overseas_auth_order_amount;
          for (var i = 0; i < response.body.take_areas.length; i++) {
            this.columns.push(response.body.take_areas[i].name)
        }
        this.text = this.productObj.take_area;
        this.map = this.productObj.map_path;
        this.setAddress();
        this.setVerified();
        this.sumNum();
        this.initCoupon(this.productObj.member_coupon_list);
        this.initDisabledCoupon(this.productObj.member_coupon_disabled_list);

        let warehouseType = this.productObj.product_model_list[0].warehouse_type;
        if(warehouseType == 0 ||(warehouseType == 1 && parseFloat(this.productObj.total_price) > parseFloat(this.domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(this.productObj.total_price) > parseFloat(this.overseasAuthOrderAmount))){
          let memberKycModel = this.productObj.member_kyc_model;
          if(memberKycModel == null || memberKycModel.card_number == null){
            Dialog.confirm({
              message: "请先实名认证",
              confirmButtonText:"确定",
              confirmButtonColor:"#000"
            }).then(() => {
              this.toVerifiedPay()
            }).catch(() => {
              if(this.fromUrl.indexOf("productDetail") != -1){
                this.$router.back()
              }else{
                this.$router.push("cart")
              }
            })
          }
        }
      });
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
    getImgUrl(name){
      return getImgUrl() + name;
    },
    //缓存数据并跳转订单支付页面
    setOrderData() {
      const ORDEROBJ = JSON.parse(localStorage.getItem("orderObj")) || {}
      ORDEROBJ.type = 1
      ORDEROBJ.warehouseType = this.warehouseType,
      ORDEROBJ.orderId = undefined
      getPayType({ warehouse_type: this.warehouseType, id: ORDEROBJ.orderId}).then(res => {
        const payType = res.body.pay_type
        ORDEROBJ.uepay = payType.uepay ? payType.uepay : null
        localStorage.setItem("orderObj",JSON.stringify(ORDEROBJ))
        this.$router.push({ name: 'pay', params: {type: 1, warehouseType: this.warehouseType, hasUePay: payType.uepay ? true : false}})
      })
    },
    pay() {
      if(!this.checkSubmit()){
        return false;
      }
      //清除cookie中所存的商品id
      removeCartIdsCookie();
      checkWarehouseInventory().then(response => {
        const code = response.head.code;
        if (code === "00") {
          let message = "";
          if (this.warehouseType === 1) {
            message = "<span style='color: #e62129;'>由于商品的特殊性，在商品签收后不可申请退款</span>";
          } else if (this.warehouseType === 2) {
            message = "<span style='color: #e62129;'>由于商品的特殊性，在商品提取后不可申请退款</span>";
          }
          if (this.warehouseType !== 0) {
            Dialog.confirm({
              message: message,
              confirmButtonText: "确定",
              confirmButtonColor: "#000"
            }).then(() => {
              this.setOrderData()
              // this.$router.push({name: 'pay', params: {type: 1, warehouseType: this.warehouseType}})
            })
          } else {
            this.setOrderData()
            // this.$router.push({name: 'pay', params: {type: 1, warehouseType: this.warehouseType}})
          }

        } else {
          Dialog.alert({
            message: response.head.message,
            confirmButtonText: "确定",
            confirmButtonColor: "#000"
          }).then(() => {
            if (response.head.code == '01') {
              if(this.fromUrl.indexOf("productDetail") != -1){
                this.$router.back()
              }else{
                this.$router.push("cart")
              }
            }

          })
        }
      });
    },
    certificatePhone(str){
      if(str && str != null){
        return str.replace(/^(.{3})(?:\w+)(.{4})$/, "\$1****\$2");
      }
    },
    toAddressPay(){
      this.$router.push('addressPay')
    },
    toVerifiedPay(){
      this.$router.push({name:'verifiedPartEdit',params:{type:1}})
    },
    //选择收货地址后回调
    setAddress(){
      var addressId = this.$route.params.addressId;
      if(addressId && addressId != null){
        getReceiveAddress({id:addressId}).then(response => {
          console.log("getReceiveAddress::",response)
          var re = response.body;
          var address = {
            default_status:re.default_status,
            member_receive_address_id:re.id,
            name:re.name,
            phone_number:re.phone_number,
          }
          address.detail_address = re.province + re.city + re.region + re.detail_address;
          this.productObj = response.body.place_order_model;
        });
      }
    },
    //选择收货地址后回调
    setVerified(){
      var verifiedId = this.$route.params.verifiedId;
      if(verifiedId && verifiedId != null){
        getKYCInfo({id:verifiedId}).then(response => {
          console.log("getKYCInfo::",response)
          var re = response.body;
          var verified = {
            kyc_info_id:re.id,
            real_name:re.real_name,
            card_number:re.card_number,
          }
          this.productObj.member_kyc_model = verified;
        });
      }
    },
    setIntegral(type,index){
      setIntegral({is_integration:this.productObj.is_integration}).then(response => {
        this.productObj = response.body.place_order_model;
        console.log("setIntegral::",this.productObj)
        if(type == 1){
          this.selectCoupon(this.coupons[index].id,0)
        }
      });
    },
    selectCoupon(id,type){
      selectCoupon({id:id,type:type}).then(response => {
        this.productObj = response.body.place_order_model;
        console.log("selectCoupon::",this.productObj)
        this.initCouponSelect(this.productObj.member_coupon_model,this.coupons,0);
        this.initCouponSelect(this.productObj.member_ship_coupon_model,this.shipCoupons,1);
      });
    },
    certificateCardNumber(str){
      if(str && str != null){
        return str.replace(/^(.{7})(?:\w+)(.{4})$/, "\$1****\$2");
      }
    },
    toFixedPrice(value){
      return toFixed(value)
    },
    sumNum(){
      var list = this.productObj.product_model_list;
      var total = 0;
      for(var i = 0;i<list.length;i++){
        total = total + list[i].quantity
      }
      this.totalNum = total;
    },
    checkSubmit(){
      var re =  true;
      //验证收货地址
      let memberAddressModel = this.productObj.member_address_model;
      if (this.warehouseType !== 2) {
        if (memberAddressModel == null || memberAddressModel.member_receive_address_id == null) {
          Dialog.alert({
            message: "请选择收货地址",
            confirmButtonText: "确定",
            confirmButtonColor: "#000"
          }).then(() => {
          })
          re = false;
        }
      }
      //验证实名认证信息
      let warehouseType = this.productObj.product_model_list[0].warehouse_type;
      if(warehouseType == 0 ||(warehouseType == 1 && parseFloat(this.productObj.total_price) > parseFloat(this.domesticAuthOrderAmount)) || (warehouseType == 2 && parseFloat(this.productObj.total_price) > parseFloat(this.overseasAuthOrderAmount))){
        let memberKycModel = this.productObj.member_kyc_model;
        if(memberKycModel == null || memberKycModel.card_number == null){
          Dialog.alert({
            message: "请选择实名认证信息",
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
          re =false;
        }
      }
      if(this.productObj.take_area == null && warehouseType === 2){
        Dialog.alert({
          message: "请选择提货地址",
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        re =false;
      }
      // if(warehouseType == 1 && parseFloat(this.productObj.total_price) > parseFloat(this.domesticAuthOrderAmount)){
      //
      // }
      // if(warehouseType == 2 && parseFloat(this.productObj.total_price) > parseFloat(this.overseasAuthOrderAmount)){
      //
      // }
      var productObj = this.productObj;
      if(productObj.pay_price-productObj.ship_coupon_price-productObj.coupon_price-productObj.member_discount_amount <= 0){
        Dialog.alert({
          message: "订单金额错误，请联系客服",
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        re =false;
      }

      if(getCurrency().trim()=='CNY') {
        if(this.productObj.note == "undefined" || this.productObj.note == null || this.productObj.note =="") {
          Dialog.alert({
            message: "请填写备注！",
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
          re =false;
        }
      }


      return re;
    },
    areaShow() {
      this.show = true
    },
    onConfirm(value, index) {
      this.text = value;
      checkTakeArea({area: value}).then(response =>{
        this.productObj.take_area = value;
        this.productObj = response.data.body.place_order_model;
        this.map = this.productObj.map_path
      })
      this.show = false
    },
    buildQrcode(){
      this.mapShow = true;
    },
    initCoupon(obj){
      this.coupons = [];
      this.shipCoupons = [];
      var coupon = null;
      for(var i=0;i<obj.length;i++){
        coupon = {};
        this.setCoupon(coupon,obj[i])
        if(obj[i].type == 0){
          if(obj[i].discount_type == 0){
            coupon.condition = "满" + obj[i].min_point + this.getShopCurrencyName() + "可用";
            coupon.unitDesc = this.getShopCurrencyName()
          }else if(obj[i].discount_type == 1){
            coupon.condition = "满" + obj[i].min_point + "件可用";
            coupon.unitDesc = "折"
          }else{
            coupon.condition = "满" + obj[i].min_point + this.getShopCurrencyName() + "可用";
            coupon.unitDesc = "折"
          }
          if(obj[i].use_type == 0){
            coupon.description = "全场优惠券"
          }else{
            coupon.description = "仅" + obj[i].limited_name + "可用"
          }
          this.coupons.push(coupon)
        }else{
          coupon.condition = "运费优惠券";
          coupon.unitDesc = this.getShopCurrencyName()
          this.shipCoupons.push(coupon);
        }
      }
      console.log('obj', obj)
      this.initCouponSelect(this.productObj.member_coupon_model,this.coupons,0);
      this.initCouponSelect(this.productObj.member_ship_coupon_model,this.shipCoupons,1);
    },
    initCouponSelect(obj,list,type){
      if(obj.member_coupon_id && obj.member_coupon_id != null){
        for(var i=0;i<list.length;i++){
          if(list[i].id == obj.member_coupon_id){
            if(type == 0){
              this.chosenCoupon = i;
              list[i].value = this.toFixedPrice(parseFloat(this.productObj.coupon_price)*100)
            }else{
              this.chosenShipCoupon = i;
              list[i].value = this.toFixedPrice(parseFloat(this.productObj.ship_coupon_price)*100)
            }
          }
        }
      }
    },
    initDisabledCoupon(obj){
      this.disabledCoupons = [];
      this.shipDisabledCoupons = [];
      var coupon = null;
      for(var i=0;i<obj.length;i++){
        coupon = {};
        this.setCoupon(coupon,obj[i])
        if(obj[i].type == 0){
          if(obj[i].discount_type == 0){
            coupon.condition = "满" + obj[i].min_point + this.getShopCurrencyName() + "可用";
            coupon.unitDesc = this.getShopCurrencyName()
          }else if(obj[i].discount_type == 1){
            coupon.condition = "满" + obj[i].min_point + "件可用";
            coupon.unitDesc = "折"
          }else{
            coupon.condition = "满" + obj[i].min_point + this.getShopCurrencyName() + "可用";
            coupon.unitDesc = "折"
          }
          if(obj[i].use_type == 0){
            coupon.reason = "全场优惠券"
          }else{
            coupon.reason = "仅" + obj[i].limited_name + "可用"
          }
          this.disabledCoupons.push(coupon)
        }else{
          coupon.condition = "运费优惠券";
          coupon.unitDesc = this.getShopCurrencyName();
          this.shipDisabledCoupons.push(coupon);
        }
      }
    },
    setCoupon(coupon,obj){
      coupon.id = obj.member_coupon_id;
      coupon.startAt = obj.start_time;
      coupon.endAt = obj.end_time;
      coupon.name = obj.name;
      coupon.value = parseFloat(obj.amount)*100;
      coupon.valueDesc = obj.amount;
    },
    enlarge(){
      this.mapImgShow = true
    },
    setOrderNote(){
      console.log("setOrderNote:",this.productObj.note);
      setOrderNote({note: this.productObj.note}).then(response =>{
        if(response.head.code != "00"){
          Dialog.alert({
            message: response.head.message,
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
        }
      })
    },
    getTitle() {
      if (getPlatFormType() !== "CN") {
          return "可用" + this.productObj.integration + "积分抵用" + this.productObj.integration_price + getCurrency()+"（每次最少兑换积分："+this.useUnit+"）";
      }else {
        return "可用" + this.productObj.integration + "积分抵用" + this.productObj.integration_price + "元"+"（每次最少兑换积分："+this.useUnit+"）";
      }
    },
    getShopCurrencyName() {
      if (getPlatFormType() !== "CN") {
        return getCurrency();
      } else {
        return "元"
      }
    },
    getPlatFormType(){
       return getPlatFormType();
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
/deep/ .van-cell{
  padding: 10px 10px;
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
  width: 33%;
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
  margin: -50px 15px 10px;
}
.address-integral,
.remarks{
  margin-bottom: 15px;
  border-radius: 10px;
  align-items: center;
  /deep/ .van-switch {

  }
  .van-cell__title{
    flex: 1;
  }
  .van-cell__value{
    justify-content: flex-end;
    display: flex;
    flex: initial;
  }
  .van-cell{
    padding: 0px;
  }
  .van-cell__value{
    /deep/ input{
      text-align: right;
    }

  }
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
}
.cart-list:last-child {
  padding-top: 10px;
  border-bottom: none;
}
.cart-list-right-title {
  font-weight: 500;
  line-height: 20px;
  height: 20px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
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
.yunfei {
  color: #e62129!important;
}

.title {
  font-size: x-large;
  padding: 10px 5px 4px 15px;
}
.map-container{
  border-radius: 10px;
  width: 90%;
  .title{
    font-size: 20px;
    padding: 15px 5px 15px 15px;
  }
}
.block {
  width: 100%;
  background-color: #fff;
  img{
    width: 90%;
    margin: 0 auto;
  }
  .address-name{
    width: 90%;
    margin: 10px auto 20px;
    .p1{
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
    .p4{
      font-size: 14px;
      color: #666;
      text-align: left;
      padding-right: 10px;
      margin-bottom: 5px;
      display: flex;
      span.label_name {
        display: block;
        text-align: right;
        flex: .2;
        margin-right: 5px;
      }
      span.label_value {
        flex: 1;
        display: block;
        line-height: 20px;
        text-align: left;
      }
    }
  }

}
.addressLook{
  font-size: 15px;
  font-weight: 400;
  color: #e62129;
  margin-bottom: 10px;
  img{
    width: 18px;
    margin-left: 5px;
  }
}
.coupon_container{
  /deep/ .van-cell__title{
    position: relative;
    display: flex;
    align-items: center;
    &::before{
      content: '';
      display: inline-block;
      width: 20px;
      height: 20px;
      background-image: url(../assets/icon/coupon.png);
      background-size: 100% 100%;
      margin-right: 5px;
    }
  }
}
.remark_container{
  /deep/ .van-cell__title{
    position: relative;
    display: flex;
    height: 20px;
    line-height: 20px;
    color:#fe6f61;
    font-weight: bold;
    &::before{
      content: '';
      display: inline-block;
      width: 10px;
      height: 20px;
      //background-image: url(../assets/icon/remark.png);
      background-size: 100% 100%;
      margin-right: 5px;
    }
  }
}
@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
@media screen and (max-width: 500px) {
  .p4 {
    span.label_name {
      flex: .4 !important;
    }
  }
}

</style>

