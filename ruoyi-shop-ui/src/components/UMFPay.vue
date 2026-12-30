<template>
  <div class="UMFPay allContainer">
    <van-nav-bar
      class="header"
      title="联动国际"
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
            <b class="red">{{toFixed(umfPayObj.pay_amount||0)}}</b> 元
          </template>
        </van-cell>
        <van-cell title="手续费">
          <template #default>
            <b class="red">{{toFixed(umfPayObj.charge_amount||0)}}</b> 元
          </template>
        </van-cell>
        <van-cell title="支付金额">
          <template #default>
            <b class="red">{{toFixed((umfPayObj.pay_amount+umfPayObj.charge_amount||0))}}</b> 元
          </template>
        </van-cell>
      </van-cell-group>
      <van-cell-group>
        <van-field
          disabled
          clickable
          :value="bankTypeValue.name"
          label="银行卡类型"
          placeholder=""
        />
        <van-popup v-model="showBankType" position="bottom">
          <van-picker
            show-toolbar
            :columns="showBankTypeColumns"
            value-key="name"
            @confirm="onBankTypeConfirm"
          />
        </van-popup>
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
        <van-field  label="银行" placeholder="" v-model="umfForm.name" disabled/>
        <van-field  label="银行卡卡号" placeholder="" v-model="umfForm.bank_card" disabled/>
        <van-field label="持卡人姓名" placeholder="" v-model="umfForm.payer_name" disabled/>
        <van-field v-if="umfForm.card_type === 0" label="身份证号码" placeholder="" v-model="umfForm.citizen_id_number" disabled/>
        <van-field v-else label="身份证号码" placeholder="请输入身份证号码" v-model="umfForm.citizen_id_number"/>
        <van-field v-if="bankTypeValue.code == 'C'" label="银行卡有效期" type="number" maxlength="4" placeholder="格式YYMM" v-model="umfForm.valid_date" />
        <van-field v-if="bankTypeValue.code == 'C'" label="cvv2" placeholder="信用卡背面的3位数" v-model="umfForm.cvv2" />
      </van-cell-group>
      <van-cell-group>
        <van-field  label="手机号码" placeholder="请输入银行预留手机号" v-model="umfForm.mobile" />
        <van-field
          v-model="umfForm.sms_code"
          center
          clearable
          label="手机验证码"
          placeholder="请输入收到的短信验证码"
        >
          <template #button>
            <van-button v-show="verifyCode.show" size="small" class="sendSMS" @click="sendCode">发送验证码</van-button>
            <van-button v-show="!verifyCode.show" size="small" class="sendSMS">{{ verifyCode.count }}</van-button>
          </template>
        </van-field>
      </van-cell-group>
    </div>
    <div class="cart-footer flexContainer flexCenter">
      <div class="cart-btn" @click="pay">确认支付</div>
    </div>
  </div>

</template>


<script>
import {getCurrency} from "@/api/api";
import {Dialog, Notify} from "vant";
import {getUmfPayment,sendUmfSmsCode,umfExecutePayment} from "@/api/shop/umf";
import {submitOrder} from "@/api/shop/placeOrder";
import moment from 'moment'
import {getSysConfig} from "@/api/shop/common";
import {toFixed} from "@/utils/common";

export default {

  name: 'UMFPay',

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
      if(!this.checkForm()) {
        return false;
      }
      if(!this.umfForm.bank_card || this.umfForm.bank_card == null){
        Dialog.alert({
          message: '请先选择银行卡',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      if(!this.umfForm.sms_code || this.umfForm.sms_code == null){
        console.log("this.form",this.umfForm)
        Dialog.alert({
          message: '请输入手机验证码',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      this.isSubmit = true;
      umfExecutePayment(this.umfForm).then(response => {
        console.log("umfExecutePayment::",response)
        if(response.head.code == '00'){
          this.$router.push("/paySuccess");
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
      getUmfPayment({id:this.id,kyc_id:this.kycId,pay_type:6}).then(response => {
        console.log("getUmfPayment::",response)
        this.umfPayObj = response.body;
        this.setKyc(response.body.kyc_model)
        // this.showBankColumns = JSON.parse(this.umfPayObj.bank_list_json)
      });
    },
    setKyc(obj){
      this.checkKyc(obj);
      this.kycModel = obj;
      this.umfForm.name=obj.bank_name;
      this.umfForm.bank_card=obj.bank_account;
      this.umfForm.payer_name=obj.real_name;
      if(obj.card_type === 0){
        this.umfForm.citizen_id_number=obj.card_number;
        this.umfForm.card_type=obj.card_type;
      }
      for(var i=0;i<this.showBankTypeColumns.length;i++){
        if(obj.bank_card_type == this.showBankTypeColumns[i].code){
          this.bankTypeValue.code=this.showBankTypeColumns[i].code;
          this.bankTypeValue.name=this.showBankTypeColumns[i].name;
          this.bankTypeValue.value=this.showBankTypeColumns[i].value;
          this.umfForm.bank_type=this.showBankTypeColumns[i].value;;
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
          this.$router.push({name:'verifiedPartEdit',params:{type:3,orderId:obj.order_id,warehouseType:obj.warehouse_type}})
        })
        return ;
      }
      if(obj.card_size == 0){
        Dialog.alert({
          message: '为了保障您的资金安全，请先绑定银行卡',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
          this.$router.push({name:"verifiedEdit",params:{type:6,orderId:obj.order_id,warehouseType:obj.warehouse_type}})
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
    sendCode(){
      if(!this.checkForm()){
        return false;
      }
      this.umfForm.bank = this.bankValue.code;
      this.umfForm.bank_type = this.bankTypeValue.value;
      this.umfForm.id = this.id;
      sendUmfSmsCode(this.umfForm).then(response => {
        console.log("sendUmfSmsCode::",response)
        if(response.head.code == "00"){
          Notify({type: 'success', message: '验证码发送成功'});
          this.countDown();
        }else{
          Dialog.alert({
            message: response.head.message,
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
        }
      });
    },
    checkForm(){
      if(!this.bankValue.code || this.bankValue.code == null){
        Dialog.alert({
          message: '请先选择银行卡',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      if(!this.bankTypeValue.code || this.bankTypeValue.code == null){
        Dialog.alert({
          message: '请选择银行卡类型',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      if(this.bankTypeValue.code == 'C'){
        if(!this.umfForm.valid_date || this.umfForm.valid_date == null){
          Dialog.alert({
            message: '请输入银行卡有效期',
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
          return false;
        }
        if(!this.umfForm.cvv2 || this.umfForm.cvv2 == null){
          Dialog.alert({
            message: '请输入cvv2',
            confirmButtonText:"确定",
            confirmButtonColor:"#000"
          }).then(() => {
          })
          return false;
        }
      }
      if(!this.umfForm.bank_card || this.umfForm.bank_card == null){
        Dialog.alert({
          message: '请输入银行卡卡号',
          confirmButtonText:"确定",
          confirmButtonColor:"#000"
        }).then(() => {
        })
        return false;
      }
      if(!this.umfForm.mobile || this.umfForm.mobile == null){
        Dialog.alert({
          message: '请输入手机号码',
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
      this.$router.push({name:'verifiedUmf',params:{payType:6,orderId:this.id,warehouseType:this.warehouseType}})
    },
    certificateCardNumber(str){
      if(str && str != null){
        return str.replace(/^(.{7})(?:\w+)(.{4})$/, "\$1****\$2");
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

