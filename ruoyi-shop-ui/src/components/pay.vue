<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="订单支付"
      left-text="" left-arrow @click-left="back"
    />
    <div class="pay-status">
      <div class="pay-status-img flexContainer flexCenter"><img
        src="../assets/icon/icon_success.png"
        alt=""
      > 订单已提交</div>
      <div class="pay-status-time">
        <van-count-down
          :time="time"
          format="请在 mm 分 ss 秒内完成支付"
          @finish="finish"
        />
      </div>
      <div class="pay-status-amount">支付金额： <span class="amount-red"> {{getCurrencyType()+ ' ' +  toFixedPrice(orderObj.pay_price) }}</span></div>
      <template v-if="showChargeAmount"><div class="pay-status-amount">手续费： <span class="amount-red"> {{getCurrencyType()+ ' ' +  toFixedPrice(chargeAmount) }}</span></div></template>
      <template v-if="showChargeAmount"><div class="pay-status-amount">合计金额： <span class="amount-red"> {{getCurrencyType()+ ' ' + toFixedPrice(totalAmount) }}</span></div></template>
    </div>
    <div class="order-container">
      <div class="pay-container">
        <div class="pay-container-title">请选择支付方式</div>
        <van-radio-group v-model="radio" @change="payTypeChange">
          <van-cell-group>
            <van-cell
              clickable
              @click="payType.alipay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.alipay.maxlimit)? returnfalse() : radio = '1'"
              v-if="payType.alipay"
            >
              <template #title>
                <div class="pay-icon">
                  <img src="../assets/icon/icon_pay_alipay.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.alipay.maxlimit>0">{{payLimniName}}{{payType.alipay.maxlimit.toFixed(2)}} {{getCurrencyType()}}</p>
                        <p v-if="payType.alipay.enabled_charge" class="enabledCharge">需要支付{{ (payType.alipay.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="1" :disabled="payType.alipay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.alipay.maxlimit) ? true : false"/>
              </template>
            </van-cell>

            <van-cell
              clickable
              @click="payType.wechat.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.wechat.maxlimit)? returnfalse() : radio = '2'"
              v-if="payType.wechat"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/icon_pay_wechat.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.wechat.maxlimit>0">{{payLimniName}}{{payType.wechat.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.wechat.enabled_charge " class="enabledCharge">需要支付{{ (payType.wechat.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="2" :disabled="payType.wechat.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.wechat.maxlimit) ? true : false"/>
              </template>
            </van-cell>
            <van-cell
              clickable
              @click="payType.umf_desk.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_desk.maxlimit)? returnfalse() : radio = '4'"
              v-if="payType.umf_desk"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/ldzf_syt.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.umf_desk.maxlimit>0">{{payLimniName}}{{payType.umf_desk.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.umf_desk.enabled_charge" class="enabledCharge">需要支付{{ (payType.umf_desk.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="4" :disabled="payType.umf_desk.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_desk.maxlimit) ? true : false"/>
              </template>
            </van-cell>
            <van-cell
              clickable
              @click="payType.umf_wx_public.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_wx_public.maxlimit)? returnfalse() : radio = '5'"
              v-if="payType.umf_wx_public"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/ldzf_wxzf.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.umf_wx_public.maxlimit>0">{{payLimniName}}{{payType.umf_wx_public.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.umf_wx_public.enabled_charge" class="enabledCharge">需要支付{{ (payType.umf_wx_public.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="5" :disabled="payType.umf_wx_public.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_wx_public.maxlimit) ? true : false"/>
              </template>
            </van-cell>

            <van-cell
              clickable
              @click="payType.umf_domestic_wx_public.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_domestic_wx_public.maxlimit)? returnfalse() : radio = '20'"
              v-if="payType.umf_domestic_wx_public"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/ldzf_wxzf.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.umf_domestic_wx_public.maxlimit>0">{{payLimniName}}{{payType.umf_domestic_wx_public.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.umf_domestic_wx_public.enabled_charge" class="enabledCharge">需要支付{{ (payType.umf_domestic_wx_public.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="20" :disabled="payType.umf_domestic_wx_public.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_domestic_wx_public.maxlimit) ? true : false"/>
              </template>
            </van-cell>
            <van-cell
              clickable
              @click="payType.umf_bank_card.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_bank_card.maxlimit) ? returnfalse() : radio = '6' "
              v-if="payType.umf_bank_card"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/ldzf_xszf.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.umf_bank_card.maxlimit>0">{{payLimniName}}{{payType.umf_bank_card.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.umf_bank_card.enabled_charge" class="enabledCharge">需要支付{{ (payType.umf_bank_card.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="6" :disabled="payType.umf_bank_card.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.umf_bank_card.maxlimit)?true:false"/>
              </template>
            </van-cell>

            <van-cell
                clickable
                @click="payType.ums_dh_wx_pay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.ums_dh_wx_pay.maxlimit)? returnfalse() : radio = '21'"
                v-if="payType.ums_dh_wx_pay"
            >
              <template #title>
                <div class="pay-icon"><img class="img2" src="../assets/icon/ums_wx.png" alt="">
                  <div class="paylimit-row">
                    <p class="paylimit" v-if="payType.ums_dh_wx_pay.maxlimit>0">{{payLimniName}}{{payType.ums_dh_wx_pay.maxlimit.toFixed(2)}} {{getCurrencyType()}}</p>
                    <p v-if="payType.ums_dh_wx_pay.enabled_charge" class="enabledCharge">需要支付{{ (payType.ums_dh_wx_pay.charge_percent * 100).toFixed(2) }}%手续费</p>
                  </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="21" :disabled="payType.ums_dh_wx_pay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.ums_dh_wx_pay.maxlimit) ? true : false"/>
              </template>
            </van-cell>


            <van-cell
                clickable
                @click="payType.ums_dh_bank_pay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.ums_dh_bank_pay.maxlimit) ? returnfalse() : radio = '22' "
                v-if="payType.ums_dh_bank_pay"
            >
              <template #title>
                <div class="pay-icon"><img class="img2" src="../assets/icon/ums_bank.png" alt="">
                  <div class="paylimit-row">
                    <p class="paylimit" v-if="payType.ums_dh_bank_pay.maxlimit>0">{{payLimniName}}{{payType.ums_dh_bank_pay.maxlimit.toFixed(2)}} {{getCurrencyType()}}</p>
                    <p v-if="payType.ums_dh_bank_pay.enabled_charge" class="enabledCharge">需要支付{{ (payType.ums_dh_bank_pay.charge_percent * 100).toFixed(2) }}%手续费</p>
                  </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="22" :disabled="payType.ums_dh_bank_pay.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.ums_dh_bank_pay.maxlimit)?true:false"/>
              </template>
            </van-cell>


            <van-cell
              clickable
              @click="payType.easylink.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.easylink.maxlimit)? returnfalse() : radio = '7'"
              v-if="payType.easylink"
            >
              <template #title>
                <div class="pay-icon">
                  <img src="../assets/icon/icon_pay_unionpay.png" alt="">
                    <div class="paylimit-row">
                      <p class="paylimit" v-if="payType.easylink.maxlimit>0">{{payLimniName}}{{payType.easylink.maxlimit.toFixed(2)}} {{getCurrencyType()}} {{payType.easylink.enabledCharge}}</p>
                      <p v-if="payType.easylink.enabled_charge" class="enabledCharge">需要支付{{ (payType.easylink.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>

              </template>
              <template #right-icon>
                <van-radio name="7" :disabled="payType.easylink.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.easylink.maxlimit) ? true : false"/>
              </template>
            </van-cell>
            <van-cell
              clickable
              @click="payType.bank.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.bank.maxlimit)? returnfalse() : radio = '3'"
              v-if="payType.bank &&  orderObj.pay_price >= bankMaxAmount"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/icon_pay_bank.png" alt="">
                    <div class="paylimit-row">
                      <p class="paylimit" v-if="payType.bank.maxlimit>0">{{payLimniName}}{{payType.bank.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                      <p v-if="payType.bank.enabled_charge" class="enabledCharge">需要支付{{ (payType.bank.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="3" :disabled="payType.bank.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.bank.maxlimit) ? true : false"/>
              </template>
            </van-cell>
            <van-cell
              clickable
              @click="payType.cash.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.cash.maxlimit)? returnfalse() : radio = '8'"
              v-if="payType.cash"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/icon_pay_cash.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.cash.maxlimit>0">{{payLimniName}}{{payType.cash.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.cash.enabled_charge" class="enabledCharge">需要支付{{ (payType.cash.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="8" :disabled="payType.cash.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.cash.maxlimit) ? true : false"/>
              </template>
            </van-cell>
            <van-cell
              clickable
              @click="payType.cheque.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.cheque.maxlimit)? returnfalse() : radio = '10'"
              v-if="payType.cheque"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/icon_pay_check.png" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.cheque.maxlimit>0">{{payLimniName}}{{payType.cheque.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.cheque.enabled_charge" class="enabledCharge">需要支付{{ (payType.cheque.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="10" :disabled="payType.cheque.maxlimit!=0 && getBig(orderObj.pay_price).gte(payType.cheque.maxlimit) ? true : false"/>
              </template>
            </van-cell>

            <!-- 极易付-微信支付-->
            <van-cell
              clickable
              @click="chooseUePay"
              v-if="payType.uepay && isWeixin()"
            >
              <template #title>
                <div class="pay-icon"><img src="../assets/icon/icon_pay_uepay_2.jpg" alt="">
                    <div class="paylimit-row">
                        <p class="paylimit" v-if="payType.uepay.maxlimit>0">{{payLimniName}}{{payType.uepay.maxlimit.toFixed(2)}} {{getCurrencyType()}} </p>
                        <p v-if="payType.uepay.enabled_charge" class="enabledCharge">需要支付{{ (payType.uepay.charge_percent * 100).toFixed(2) }}%手续费</p>
                    </div>
                </div>
              </template>
              <template #right-icon>
                <van-radio name="15" :disabled="payType.uepay.maxlimit != 0 && getBig(orderObj.pay_price).gte(payType.uepay.maxlimit) ? true : false"/>
              </template>
            </van-cell>

          </van-cell-group>
        </van-radio-group>
      </div>
    </div>

    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="pay">立即支付</div>
    </div>

    <!-- 提示弹框 -->
    <van-dialog v-model="showDialog" title="提示"  class="uepay-dialog" show-cancel-button @confirm="pay">
      <p class="uepay-tip">敬请留意：因极易付 微信只支持MOP结算，而商城产品以HKD计价。因此商城将按汇率1.0315将本次订单金额换汇成MOP。</p>
      <p class="uepay-tip color-text">订单金额（HKD）：{{ toFixedPrice(orderObj.pay_price) }}</p>
      <p class="uepay-tip color-text">汇率：{{ orderObj.exchange_rate }}</p>
      <p class="uepay-tip color-text">换汇金额（MOP）：{{ toFixedPrice(orderObj.mop_price)}}</p>
    </van-dialog>
  </div>
</template>

<script>
import {getCurrency,getPlatFormType} from "@/api/api";
import chat from "@/assets/icon/chat.png"
import {Dialog} from "vant";
import {payOrder, submitOrder,getPayType,queryOrder,getOpenIdData} from "@/api/shop/placeOrder";
import {getSysConfig} from "@/api/shop/common";
import {toFixed,getQueryObject} from "@/utils/common";
import {getMemberProfile} from "@/api/shop/personal";
import {Big} from "big.js";
import {updateOrderChargeAmount} from "../api/shop/order";
import {Decimal} from "decimal.js";

export default {

  name: 'pay',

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
      time: 1 * 20 * 60 * 1000,
      radio: null,
      isPay:false,
      orderObj:{},
      bankLimit: true,
      orderId:null,
      payType: {},
      warehouseType:null,
      bankMaxAmount:9999999999,
      outOrderId:null,
      payLimniName:'限额：',
      code: null,
      wechatPayConfig: {},
      showDialog: false,
      showChargeAmount:false,
      chargeAmount:0,
      totalAmount:0,
    }
  },

  computed: {},

  watch: {},

  beforeRouteEnter(to,from,next) {
    if(/(micromessenger)/i.test(navigator.userAgent) && to.params.hasUePay) {
      let code = getQueryObject().code;
      if(!code) {
        const appId = 'wx97f9203bde9b2ce7'; //公众号APPID
        const href = window.location.href;
        const url = href.substr(0, href.indexOf('#')+1) + '/pay'
        const local = encodeURIComponent(url); //重定向回来的地址
        window.location.href = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${appId}&redirect_uri=${local}&response_type=code&scope=snsapi_base&state=1#wechat_redirect`
      }else {
        next(vm => {
          vm.code = code
        })
      }
    }else {
      next()
    }
  },
  async created() {
    this.getBankLimitAmount();
    await this.initPayType();
    if(!this.isUepayWechatPay()) {
      this.initPay();
    }
    let code = getQueryObject().code;
    if(code) {
      this.code = getQueryObject().code
      this.getOpenId(this.code)
    }
    if(this.isPay){
      this.submitOrder();
    }
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
    returnfalse () {
      return false;
    },
    getBig(n) {
      return new Big(n||0);
    },
    getCurrencyType(){
      return getCurrency();
    },
    getPlatForm(){
      return getPlatFormType();
    },
    back() {
      this.$router.push('/order?type=1')
    },
    getOrderObj() {
      return JSON.parse(localStorage.getItem("orderObj")) || {}
    },
    initPay(){
      if(this.getCurrencyType().indexOf("CNY")>-1) {
        this.payLimniName="限额："
      }
      var type = this.$route.params.type;
      if(!type && type != 1){
        // Dialog.alert({
        //   message: '当前没有可提交的订单',
        //   confirmButtonText:"确定",
        //   confirmButtonColor:"#000"
        // }).then(() => {
        //   this.$router.push('/order?type=1')
        // })
        this.$router.push('/order?type=1')
      }else{
        var orderId = this.$route.params.orderId;
        var warehouseType = this.$route.params.warehouseType;
        this.warehouseType = warehouseType
        this.orderId = orderId
        this.isPay = true;
        console.log("warehouseType::",warehouseType)
        getPayType({warehouse_type:warehouseType,id:orderId}).then(response => {
          console.log("getPayType::",response)
           this.payType = response.body.pay_type
          // this.time = response.body.time
          this.outOrderId = response.body.out_order_id;
        });
      }
    },
    //地址栏有code时执行，与极易付-微信支付相关
    async initPayType() {
      const ORDER_OBJ = this.getOrderObj()
      var orderId = this.$route.params.orderId || ORDER_OBJ.orderId;
      var warehouseType = this.$route.params.warehouseType || ORDER_OBJ.warehouseType;
      this.warehouseType = warehouseType
      this.orderId = orderId
      this.isPay = true;
      const res = await getPayType({warehouse_type:warehouseType,id:orderId})
      this.payType = res.body.pay_type
      console.log('payType',this.payType)
      this.outOrderId = res.body.out_order_id;
    },
    submitOrder(){
      var orderId = this.orderId
      submitOrder({order_id:orderId}).then(response => {
        const code = response.head.code;
        console.log("submitOrder::",response)
        if (code == '01') {
          Dialog.alert({
            message: response.head.message
          }).then(() => {
            // this.$router.push({name:'verifiedPartEdit',params:{type:5,orderId:this.orderObj.order_id,warehouseType:this.warehouseType}})

            this.$router.push("/payFail")
            return false;
          })
          //   return false;
        }

        let ORDER_OBJ = this.getOrderObj()
        this.orderObj = response.body;
        this.bankLimit = response.body.bank_limit;
        //地址栏获取code后，如若点击刷新页面，跳转订单列表
        //有极易付-微信支付支付条件时执行
        if(this.payType.uepay && this.isWeixin()) {

          ORDER_OBJ.body = response.body
          localStorage.setItem("orderObj", JSON.stringify(ORDER_OBJ))
        }
        if(!this.orderObj.time || this.orderObj.time < 0) {
          this.toOrderList();
          return;
        }else {
          this.time = response.body.time;
        }
      });
    },
    pay(){
      if(this.radio == null){
        Dialog.alert({
          message: '请选择支付方式',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return ;
      }
      const payTypeObj = this.getPayTypeObj(this.radio)
      if (payTypeObj.enabled_charge) {
        Dialog.confirm({
          message: `本次支付需要收取额外的手续费：</br><p style="color: red">${this.toFixedPrice(this.chargeAmount)} ${this.getCurrencyType()}</p>是否继续支付？`,
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        })
          .then(() => {
            this.continuePay();
          })
          .catch(() => {
          });

      }else{
        this.continuePay()
      }
    },
    continuePay(){
      if(this.outOrderId!= null){
        Dialog.confirm({
          message: '提示：请确保该订单没有支付，如果已支付，请勿重复支付',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
          queryOrder({order_id:this.orderObj.order_id}).then(response => {
            console.log("queryOrder::",response)
            if(response.head.code === "00"){
              let payTypeId = this.radioToId(+this.radio)
              const data ={
                id:this.orderObj.order_id,
                charge_amount:this.chargeAmount,
                pay_type:payTypeId
              }
              updateOrderChargeAmount(data).then((response)=> {
                if(response.head.code == '00') {
                  this.payUrl();
                }else {
                  Dialog.alert({
                    message: response.head.message,
                    theme: 'round-button'
                  }).then(()=>{})
                  return;
                }
              })
            }else{
              Dialog.alert({
                message: '当前订单已支付，请勿重复提交',
                confirmButtonText:"确定",
                confirmButtonColor:"#000"
              }).then(() => {
                this.$router.push('/order?type=1')
              })
            }
          });

        }).catch(() => {
          // on cancel
        });
      }else{
        let payTypeId = this.radioToId(+this.radio)
        const data ={
          id:this.orderObj.order_id,
          charge_amount:this.chargeAmount,
          pay_type:payTypeId
        }
        updateOrderChargeAmount(data).then((response)=> {
          if(response.head.code == '00') {
            this.payUrl();
          }else {
            Dialog.alert({
              message: response.head.message,
              theme: 'round-button'
            }).then(()=>{})
            return;
          }
        })
      }
    },
    initMemberProfile(html) {
      const that = this;
      getMemberProfile().then(response => {
        const profile = response.data.body;
        const realName = profile.real_name;
        const cardNumber = profile.card_number;
        const cardType = profile.card_type;
        if (!realName || !cardNumber || !(cardType + '')){
          Dialog.alert({
            message: '您还未完善实名认证，请完善'
          }).then(() => {
            this.$router.push({name:'verifiedPartEdit',params:{type:5,orderId:this.orderObj.order_id,warehouseType:this.warehouseType}})
          })
          return false;
        }
        window.location.href = html
      });
    },
    payUrl(){
      if(this.radio == '6'){
        console.log("warehouseType:::::",this.warehouseType);
        this.$router.push({path:"/UMFPay",query:{id:this.orderObj.order_id,warehouseType:this.warehouseType}})
        return ;
      }
      if(this.radio == '7'){
        console.log("warehouseType:::::",this.warehouseType);
          this.$router.push({path:"/UPOPPay",query:{id:this.orderObj.order_id,warehouseType:this.warehouseType}})
          return ;
      }
      var paramObj = {}
      if(this.radio == '15') {
        let open_id = localStorage.getItem("openId")
        paramObj = {order_id:this.orderObj.order_id,pay_type:this.radio, open_id: open_id}
      }else {
        paramObj = {order_id:this.orderObj.order_id,pay_type:this.radio}
      }
      payOrder(paramObj).then(response => {
        console.log("payOrder::",response)
        var html = '';
        if(response.head.code == '00') {
          html = response.body.html.toString();
          console.log("html::",html);
        }else {
          Dialog.alert({
            message: response.head.message,
            theme: 'round-button'
          }).then(()=>{})
          return;
        }

        if(this.radio === '4' || this.radio === '5'){
          this.initMemberProfile(html);
        }else if(this.radio === '20' || this.radio === '21' || this.radio === '22'){
          window.location.href = html
        }else if(this.radio === '15') {
          if(response.head.code == '00') {
            let config = JSON.parse(html)
            // config.package = `prepay_id=${config.prepayid}`

            this.wechatPayConfig = config
            //调用唤起支付窗口方法
            this.initWeixinJSBridge()
          }else {
            Dialog.alert({
              message: '获取支付参数失败',
              theme: 'round-button'
            }).then(() => {})
          }
          return;
        }else if(this.radio == '3' || this.radio == '8' || this.radio == '10'){
          Dialog.alert({
            message: this.getAlertMessage(parseInt(this.radio)),
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
            this.$router.push({path:"/paySuccess",query:{payType:parseInt(this.radio),orderId:this.orderObj.order_id,warehouseType:this.warehouseType}});
          })
          return ;
        }

      });
    },
    radioToId(value){
      const platForm = this.getPlatForm()
      if (platForm == "HK") {
        switch (value){
          case 10:
            return 9
          case 15:
            return 10
          default :
            return value
        }
      }else if(platForm == "CN"){
        switch (value){
          case 10:
            return 9
          case 20:
            return 10
          case 21:
            return 11
          case 22:
            return 12
          default :
            return value
        }
      }else{
        switch (value){
          case 10:
            return 9
          default :
            return value
        }
      }

    },

    getPayTypeObj(value){
      if (this.payType != null && value !=null) {
        let payTypeId = this.radioToId(+value)
        let values = Object.values(this.payType)
        if (payTypeId && values && values.length > 0) {
          return  values.filter(item=>item.id==payTypeId)[0]
        }
      }
    },

    payTypeChange(value){
      console.log('value',value)
      const payTypeObj = this.getPayTypeObj(value)
      console.log('payTypeObj',payTypeObj)
      if (payTypeObj.enabled_charge) {
        this.showChargeAmount = true
        this.chargeAmount = +((Decimal(payTypeObj.charge_percent).mul(Decimal(this.orderObj.pay_price))).toFixed(2))
        this.totalAmount =  +((Decimal(this.chargeAmount).add(Decimal(this.orderObj.pay_price))).toFixed(2))
        console.log('chargeAmount',this.chargeAmount)
      }else{
        this.chargeAmount = 0
        this.totalAmount = 0
        this.showChargeAmount = false
      }
    },
    getAlertMessage(payType){
      if(payType == 3){
        return "银行转账后，请上传汇款凭证"
      }else if(payType == 8){
        return "下单后请到店进行支付取货"
      }else if(payType == 10){
        return "开具支票后，请拍照上传"
      }
    },
    toFixedPrice(value){
      return toFixed(value)
    },
    getBankLimitAmount(){
      getSysConfig({key:"bank.transfer.limit.amount"}).then( response => {
        this.bankMaxAmount = parseInt(response.body.value);
      })
    },
    finish(){
      this.$router.push("/payFail")
    },

    // 选择极易付单选框触发
    chooseUePay() {
      if (this.payType.uepay.maxlimit != 0 && this.getBig(this.orderObj.pay_price).gte(this.payType.uepay.maxlimit)) {
        return false;
      }
      this.radio = '15'
      this.showDialog = true;
    },

    //极易付满足条件
    isUepayWechatPay() {
      return this.isWeixin() && getQueryObject().code && this.payType.uepay ? true : false
    },
    //刷新页面时跳转订单列表页面
    toOrderList() {
      if(!this.orderObj.order_id) {
        this.$router.push('/order?type=1');
        return;
      }
    },
    //判断当前浏览器是否为微信内置浏览器
    isWeixin(){
      return navigator.userAgent.indexOf("MicroMessenger")>0;
    },

    getOpenId(code) {
      let openId = localStorage.getItem("openId")
      if(!openId) {
        getOpenIdData({code}).then(res => {
          let openId = res.body.openid
          if(openId) {
            localStorage.setItem("openId",openId) //缓存openId
          }
        })
      }
    },

    initWeixinJSBridge() {
      // let params = { appId,nonceStr,package,timeStamp,signType,paySign } = data
      if (typeof WeixinJSBridge == "undefined") {
          if (document.addEventListener) {
              document.addEventListener('WeixinJSBridgeReady', this.onBridgeReady(), false);
          } else if (document.attachEvent) {
              document.attachEvent('WeixinJSBridgeReady', this.onBridgeReady());
              document.attachEvent('onWeixinJSBridgeReady', this.onBridgeReady());
          }
      } else {
          this.onBridgeReady();
      }
    },
    //唤起支付窗口
    onBridgeReady() {
      var that = this
      var config = this.wechatPayConfig
      WeixinJSBridge.invoke('getBrandWCPayRequest', {
          "appId": config.appid,   //公众号ID，由商户传入
          "timeStamp": config.timestamp,   //时间戳，自1970年以来的秒数
          "nonceStr": config.noncestr,      //随机串
          "package": config.package,
          "signType": config.signtype,     //微信签名方式：
          "paySign": config.paySign //微信签名
      },
      function(res) {
          if (res.err_msg == "get_brand_wcpay_request:ok") {
              // 使用以上方式判断前端返回,微信团队郑重提示：
              //res.err_msg将在用户支付成功后返回ok，但并不保证它绝对可靠。
              //跳转支付成功页面
              that.$router.push({path: "/paySuccess", query:{payType:parseInt(that.radio),orderId:that.orderObj.order_id,warehouseType:that.warehouseType}})
          } else {
		    	  console.log("取消支付或者支付失败")
		    	  that.router.push("/payFail")
		      }
      });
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
  margin: 0px 15px 10px;
}

.init-address {
  padding: 2px 10px;
  color: #fff;
  background: #fe6f61;
  border-radius: 10px;
  font-size: 12px;
}


.amount-red {
  color: #e62129 !important;
}
.pay-status {
  width: 100%;
  padding: 30px 15px;
  background: #fff;
  box-sizing: border-box;
  text-align: center;
  margin-bottom: 15px;
}
.pay-status-img {
  margin-bottom: 15px;
  font-size: 16px;
  img {
    width: 30px;
    margin-right: 10px;
  }
}
.pay-status-time {
  border-bottom: 1px solid #f4f4f4;
  margin-bottom: 20px;
  padding-bottom: 20px;
}
.pay-status-amount {
  span {
    font-size: 18px;
    font-weight: 600;
  }
}
.pay-container{
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
}
.pay-container-title{
  height: 46px;
  line-height: 46px;
  border-bottom: 1px solid #f4f4f4;
  padding: 0 16px;
}
.pay-icon{
  display: flex;
  justify-content: flex-start;
  align-items: center;
  img{
    height: 25px;
    &.img2 {
      height: 34px;
    }
  }
}

.uepay-dialog {
  /deep/ .van-dialog__header {
    padding-top: 15px;
  }
  /deep/ .van-button {
    border-radius: 30px;
  }

  .uepay-tip {
    padding: 0 10px;
    font-size: 14px;
    margin-bottom: 5px;
    &.color-text {
      color: @primary-color;
    }
  }
}
.paylimit-row {
  margin-left: 1em;
}
.enabledCharge{
  color: red;
}


@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}
</style>
