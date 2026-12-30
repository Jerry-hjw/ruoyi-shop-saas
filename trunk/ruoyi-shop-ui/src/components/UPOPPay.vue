<template>
  <div class="UMFPay allContainer">
    <van-nav-bar
      class="header"
      title="银联国际"
      left-text="" left-arrow @click-left="back"
    >
    </van-nav-bar>
    <div class="UMFPay_main">
      <div class="address-container">
        <div class="address-container-list" @click="toVerifiedUmf()" v-if="kycModel!=null && kycModel.id != null">
          <div class="address-title">银行卡信息</div>
          <div class="flexContainer flexBetween">
            <div class="address-left"><img
              src="../assets/icon/icon_protect_red.png"
              alt=""
            ></div>
            <div class="flexAuto address-center">
              <div>
                <span>{{kycModel.real_name}}</span> <span>{{certificateCardNumber(kycModel.bank_account)}}</span>
              </div>
            </div>
            <div class="address-right"> <img
              src="../assets/icon/cart_right.png"
              alt=""
            ></div>
          </div>
        </div>
        <div class="address-container-list" @click="toVerifiedUmf()" v-else>
          <div class="address-title">银行卡信息</div>
          <div class="flexContainer flexBetween">
            <div class="address-left"><img
              src="../assets/icon/icon_protect_red.png"
              alt=""
            ></div>
            <div class="flexAuto address-center">
              <div>
                <span>请先选择银行卡</span>
              </div>
            </div>
            <div class="address-right"> <img
              src="../assets/icon/cart_right.png"
              alt=""
            ></div>
          </div>
        </div></div>
      <van-cell-group>
        <!--<van-cell title="收款方" value="酒微仓" />-->
        <van-cell title="商户订单" :value=umfPayObj.order_sn />
        <van-cell title="订单时间" :value=dateFormat(umfPayObj.create_time) />
        <van-cell title="订单金额">
          <template #default>
            <b class="red">{{toFixed(umfPayObj.pay_amount)}}</b>{{getShopCurrencyName()}}
          </template>
        </van-cell>
        <van-cell title="手续费">
          <template #default>
            <b class="red">{{toFixed(umfPayObj.charge_amount||0)}}</b>{{getShopCurrencyName()}}
          </template>
        </van-cell>
        <van-cell title="应付金额">
          <template #default>
            <b class="red">{{toFixed((umfPayObj.pay_amount+umfPayObj.charge_amount||0))}}</b>{{getShopCurrencyName()}}
          </template>
        </van-cell>
      </van-cell-group>
      <van-cell-group>
<!--        <van-field-->
<!--          disabled-->
<!--          clickable-->
<!--          :value="bankTypeValue.name"-->
<!--          label="银行卡类型"-->
<!--          placeholder=""-->
<!--        />-->
<!--        <van-popup v-model="showBankType" position="bottom">-->
<!--          <van-picker-->
<!--            show-toolbar-->
<!--            :columns="showBankTypeColumns"-->
<!--            value-key="name"-->
<!--            @confirm="onBankTypeConfirm"-->
<!--          />-->
<!--        </van-popup>-->
        <!--        <van-field-->
        <!--          readonly-->
        <!--          clickable-->
        <!--          :value="bankValue.name"-->
        <!--          label="银行"-->
        <!--          placeholder="点击选择银行"-->
        <!--          @click="showBank = true"-->
        <!--        />-->
        <!--        <van-popup v-model="showBank" position="bottom">-->
        <!--          <van-picker-->
        <!--            show-toolbar-->
        <!--            :columns="showBankColumns"-->
        <!--            value-key="nameZh"-->
        <!--            @confirm="onBankConfirm"-->
        <!--            @cancel="showBank = false"-->
        <!--          />-->
        <!--        </van-popup>-->
<!--        <van-field  label="银行" placeholder="" v-model="umfForm.name" disabled/>-->
        <van-field  label="银行卡卡号" placeholder="" v-model="umfForm.bank_card" disabled/>
        <van-field label="持卡人姓名" placeholder="" v-model="umfForm.payer_name" disabled/>
        <van-field label="证件类型" placeholder="" v-model="umfForm.card_type" disabled/>
        <van-field label="证件号码" placeholder="" v-model="umfForm.citizen_id_number" disabled/>
      </van-cell-group>
    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="pay">确认支付</div>
    </div>
  </div>

</template>


<script>
import {Dialog, Notify} from "vant";
import {getUmfPayment} from "@/api/shop/umf";
import {payByUpop} from "@/api/shop/upop";
import moment from 'moment'
import {getSysConfig} from "@/api/shop/common";
import {toFixed} from "@/utils/common";
import {getCurrency, getPlatFormType} from "@/api/api";

export default {

  name: 'UPOPPay',

  mixins: [],

  components: {
  },

  props: {},

  data() {
    return {
      bankValue: {code:null,name:null},
      showBankColumns: ['中国银行', '工商银行', '建设银行', '交通银行', '农业银行'],
      showBank: false,
      bankTypeValue: {code:null,name:null,value:null},
      showBankType: false,
      showBankTypeColumns:[{name:'信用卡',code:'C',value:'CREDIT_CARD'},{name:'借记卡',code:'D',value:'DEBIT_CARD'}],
      id:null,
      warehouseType:null,
      umfPayObj:{},
      umfForm:{
        id:null,
        bank_type:null,
        bank:null,
        bank_card:null,
        mobile:null,
        sms_code:null,
        valid_date:null,
        cvv2:null,
        payer_name:null,
        citizen_id_number:null,
        card_type:null
      },
      verifyCode: {
        show: true,
        count: 0,
        timer: null
      },
      time:20,
      isSubmit:false,
      kycModel:null,
    }
  },

  computed: {},

  watch: {},

  created() {
    this.initUmfPay();
    this.getTime();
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
      console.log("this.warehouseType:",this.warehouseType)
      console.log("this.orderId:",this.id)
      this.$router.push({name:'pay',params:{type:1,warehouseType:this.warehouseType,orderId:this.id}})
    },
    index(){
      this.$router.push("index");
    },
    go(page) {
      this.$router.push(page);
    },
    pay(){
      if(this.isSubmit){
        Dialog.alert({
          message: '请勿重复提交支付',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      if(this.umfPayObj.pay_amount != null && this.umfPayObj.pay_amount > 350000){
        Dialog.alert({
          message: '已超出支付渠道交易金额上限',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      if(!this.checkForm()){
        return false;
      }
      this.isSubmit = true;
      payByUpop(this.umfForm).then(response => {
        console.log("payByUpop::",response)
        if(response.head.code == '00'){
          var html = response.body.html.toString();
          var begin = html.indexOf('action="')+8;
          var end = html.indexOf('" method="post"');
          var url = html.substring(begin,end)
          console.log("begin:",begin);
          console.log("end:",end);
          console.log("url:",url);
          window.location.href = url
        }else{
          this.isSubmit=false
          Dialog.alert({
            message: response.head.message,
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
        }

      });
    },
    onBankConfirm(value) {
      console.log("this:::",value)
      this.bankValue.code = value.code;
      this.bankValue.name = value.nameZh;
      this.showBank = false;
    },
    onBankTypeConfirm(value) {
      this.bankTypeValue.code = value.code;
      this.bankTypeValue.name = value.name;
      this.showBankType = false;
    },
    initUmfPay(){
      this.id = this.$route.query.id;
      this.warehouseType = this.$route.query.warehouseType;
      this.kycId = this.$route.query.kycId;
      console.log("query:",this.$route.query)
      // if(!this.id || this.id == null){
      //   Dialog.alert({
      //     message: '当前没有可提交的订单',
      //     confirmButtonText:"确定",
      //     confirmButtonColor:"#000"
      //   }).then(() => {
      //     this.$router.push('/index')
      //   })
      //   return
      // }
      getUmfPayment({id:this.id,kyc_id:this.kycId,pay_type:7}).then(response => {
        console.log("getUmfPayment::",response)
        this.umfPayObj = response.body;
        this.setKyc(response.body.kyc_model)
        // this.showBankColumns = JSON.parse(this.umfPayObj.bank_list_json)
      });
    },
    setKyc(obj){
      this.checkKyc(obj);
      this.kycModel = obj;
      this.umfForm.payer_name=obj.real_name;
      this.umfForm.card_type=this.cardTypeFormat(obj.card_type)
      this.umfForm.citizen_id_number=obj.card_number;
      if(obj.id != null){
        this.umfForm.name=obj.bank_name;
        this.umfForm.bank_card=obj.bank_account;
        for(var i=0;i<this.showBankTypeColumns.length;i++){
          if(obj.bank_card_type == this.showBankTypeColumns[i].code){
            this.bankTypeValue.code=this.showBankTypeColumns[i].code;
            this.bankTypeValue.name=this.showBankTypeColumns[i].name;
            this.bankTypeValue.value=this.showBankTypeColumns[i].value;
            this.umfForm.bank_type=this.showBankTypeColumns[i].value;;
          }
        }
      }
      this.bankValue.code = obj.bank_code;
      this.umfForm.bank = this.bankValue.code;
      this.id=obj.order_id;
      this.warehouseType=obj.warehouse_type;
      const query = {id:this.id,warehouseType:this.warehouseType};
      this.$router.push({ path: this.$route.path, query })
    },
    checkKyc(obj){
      if(obj == null || ( obj.real_name == null && obj.card_size === 0)){
        Dialog.alert({
          message: '为了保障您的资金安全，请先进行实名认证和绑定银行卡',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
          this.$router.push({name:'verifiedPartEdit',params:{type:2,orderId:obj.order_id,warehouseType:obj.warehouse_type}})
        })
        return ;
      }
      if(obj.card_size == 0){
        Dialog.alert({
          message: '为了保障您的资金安全，请先绑定银行卡',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
          this.$router.push({name:"verifiedEdit",params:{type:5,orderId:obj.order_id,warehouseType:obj.warehouse_type}})
        })
        return ;
      }
    },
    dateFormat(value){
      if(value && value != null){
        return moment(value).format('YYYY-MM-DD HH:mm:ss');
      }
      return value
    },
    toFixed(value){
      return toFixed(value)
    },
    cardTypeFormat(value){
      if (value == 0){
        return '身份证';
      }else if (value == 1){
        return '护照';
      }else if (value == 2){
        return '港澳台居民身份证';
      }else if (value == 3){
        return '港澳居民往来大陆通行证（香港）';
      }else if (value == 4){
        return '台湾居民往来大陆通行证';
      }else if(value == 5){
        return '外国人永久居留身份证';
      }else if (value == 6){
        return '港澳居民居住证';
      }else if (value == 7){
        return '台湾居民居住证';
      }else if (value == 8){
        return '内地居民港澳通行证';
      }else if (value == 9){
        return '军官证';
      }else if (value == 10){
        return '警官证';
      }else if (value == 11){
        return '士兵证';
      }else if(value == 12){
        return '港澳居民往来大陆通行证（澳门）'
      }
      else {
        return '';
      }
    },
    checkForm(){
      // if(!this.bankValue.code || this.bankValue.code == null){
      //   Dialog.alert({
      //     message: '请选择银行',
      //     confirmButtonText:"确定",
      //     confirmButtonColor:"#000"
      //   }).then(() => {
      //   })
      //   return false;
      // }
      // if(!this.bankTypeValue.code || this.bankTypeValue.code == null){
      //   Dialog.alert({
      //     message: '请选择银行卡类型',
      //     confirmButtonText:"确定",
      //     confirmButtonColor:"#000"
      //   }).then(() => {
      //   })
      //   return false;
      // }
      if(!this.umfForm.bank_card || this.umfForm.bank_card == null){
        Dialog.alert({
          message: '请先选择银行卡',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      return true;
    },
    countDown() {
      const TIME_COUNT = this.time;
      if (!this.verifyCode.timer) {
        this.verifyCode.count = TIME_COUNT;
        this.verifyCode.show = false;
        this.verifyCode.timer = setInterval(() => {
          if (this.verifyCode.count > 0 && this.verifyCode.count <= TIME_COUNT) {
            this.verifyCode.count--;
          } else {
            this.verifyCode.show = true;
            clearInterval(this.verifyCode.timer);
            this.verifyCode.timer = null;
          }
        }, 1000)
      }
    },
    getTime(){
      getSysConfig({key:"sms.code.re-obtain.time.interval"}).then( response => {
        this.time = parseInt(response.body.value);
      })
    },
    toVerifiedUmf(){
      this.$router.push({name:'verifiedUmf',params:{payType:7,orderId:this.id,warehouseType:this.warehouseType}})
    },
    certificateCardNumber(str){
      if(str && str != null){
        return str.replace(/^(.{7})(?:\w+)(.{4})$/, "\$1****\$2");
      }
    },
    getShopCurrencyName() {
      if (getPlatFormType() !== "CN") {
        return getCurrency();
      } else {
        return "元"
      }
    },
  },
};
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
@import url("~@/mytheme");
.UMFPay_main {
  /deep/ .van-cell-group{
    margin-bottom: 15px;

    /deep/ .van-cell{
      font-size: 12px;
      padding: 8px 15px;
      .van-field__label{
        color: #000;
      }
      .van-cell__value{
        font-size: 14px;
      }
      .red{
        color: @red-color4;
        margin-right: 5px;
      }
    }
    .sendSMS{
      background: @red-color4;
      color: #fff;
      border-radius: 5px;
    }
  }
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
  background: @red-color4;
  border-radius: 5px;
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
</style>

