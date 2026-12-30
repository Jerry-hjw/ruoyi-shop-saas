<template>
  <div class="layout pay">
    <h1 class="h1">联动国际</h1>
    <div class="pay_div">
      <h1 class="pay_h1">
        订单信息
      </h1>
      <p class="p1">
        <span>商户订单:</span> {{umfPayObj.order_sn}}
      </p>
      <p class="p1">
        <span>订单时间:</span> {{umfPayObj.create_time | formatDate}}
      </p>
      <p class="p1">
        <span>订单金额:</span> <span class="span2">{{getCurrency()}}{{toFixed(umfPayObj.pay_amount)}}</span>
      </p>
      <p class="p1">
        <span>手续费:</span> <span class="span2">{{getCurrency()}}{{toFixed(umfPayObj.charge_amount)}}</span>
      </p>
      <p class="p1">
        <span>支付金额:</span> <span class="span2">{{getCurrency()}}{{toFixed(umfPayObj.pay_amount + (umfPayObj.charge_amount || 0))}}</span>
      </p>
    </div>
    <div class="pay_div">
      <h1 class="pay_h1">
        支付信息
      </h1>
      <div>
        <el-form ref="form" :model="form" label-width="140px">
          <el-form-item label="选择银行卡">
            <el-select v-model="form.bankId" placeholder="请选择" style="width:300px" @change="changeBank">
              <el-option
                v-for="item in KYCInfoList"
                :key="item.id"
                :label="`${item.real_name}${item.bank_account}`"
                :value="item.id"
                :disabled="item.bank_type != 0 && item.payType != 7"
              >
                {{item.real_name}}({{item.bank_name}},{{item.bank_account}})
                <template v-if="item.bank_type != 0 && item.payType != 7">仅支持中国境内发卡行</template>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="银行卡类型">
            <el-input :value="bankCardTypeFormat(kycModel.bank_card_type)" disabled></el-input>
          </el-form-item>
          <el-form-item label="银行">
            <el-input v-model="kycModel.bank_name" disabled></el-input>
          </el-form-item>
          <el-form-item label="银行卡卡号">
            <el-input v-model="kycModel.bank_account" disabled></el-input>
          </el-form-item>
          <el-form-item label="持卡人姓名">
            <el-input v-model="kycModel.real_name" disabled></el-input>
          </el-form-item>
          <el-form-item label="身份证号码">
            <el-input v-model="kycModel.card_number" :disabled="kycModel.card_type==0" placeholder="请输入身份证号码"></el-input>
          </el-form-item>
          <template v-if="kycModel.bank_card_type == 'C'">
            <el-form-item label="银行卡有效期">
              <el-input v-model="kycModel.valid_date" placeholder="请输入银行卡有效期"></el-input>
            </el-form-item>
            <el-form-item label="cvv2">
              <el-input v-model="kycModel.cvv2" placeholder="请输入cvv2"></el-input>
            </el-form-item>
          </template>
          <br/>
          <br/>
          <el-form-item label="手机号码">
            <el-input v-model="kycModel.mobile"  placeholder="请输入银行预留手机号"></el-input>
          </el-form-item>
          <el-form-item label="手机验证码">
            <el-input v-model="kycModel.sms_code" placeholder="请输入验证码" maxlength="6">
              <template slot="suffix" >
                <el-button size="mini" type="primary" @click="sendCode" v-show="verifyCode.show">发送验证码</el-button>
                <el-button size="mini" type="primary" disabled v-show="!verifyCode.show">{{verifyCode.count}}</el-button>
              </template>

            </el-input>

          </el-form-item>
          <!-- <el-form-item label="证件类型">
            <el-input :value="cardTypeFormat(kycModel.card_type)"  disabled></el-input>
          </el-form-item>
          <el-form-item label="证件号码">
            <el-input v-model="kycModel.card_number" disabled></el-input>
          </el-form-item> -->
          <el-form-item>
            <el-button type="primary" @click="onSubmit">确认支付</el-button>

          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import {payByUpop} from "@/api/shop/upop";
import {getUmfPayment,sendUmfSmsCode,umfExecutePayment} from "@/api/shop/umf";
import {submitOrder} from "@/api/shop/placeOrder";
import {formatDate} from '@/utils/date';
import {getCurrency, getShopType} from "@/api/api";
import {getSysConfig} from "@/api/shop/common";
import {deleteKYCInfo, getKYCInfoList,modifyKYCInfoDefaultSetting } from "@/api/shop/verified";
import { mapState, mapActions, store } from "vuex";
import {toFixed} from "@/utils/common";

export default {
  name: 'UMFPay',
  props: [],
  components: {
  },
  computed: {
  },
  filters:{
    formatDate(time) {
      let date = new Date(time)
      return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
    }
  },
  data() {
    return {
      id : null,
      warehouseType : null,
      umfPayObj:{},
      kycModel:{},
      KYCInfoList:[],
      form:{
        bankId:null,
      },
      time:20,
      verifyCode: {
        show: true,
        count: 0,
        timer: null
      },

    }
  },
  async mounted() {
    this.id = this.$route.query.id;
    this.warehouseType = this.$route.query.warehouseType;
    var verifyCode={
      show: true,
      count: 0,
      timer: null
    }
    this.verifyCode = verifyCode
    this.init()

  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),

    toFixed(value){
      return toFixed(value)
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
      this.getUmfPayment()
      this.initKYCInfoList()
      this.getTime()
    },
    async getUmfPayment(){
      const params = {
        id:this.id,
        kyc_id:this.form.bankId,
        pay_type:6
      };
      this.loadingOpen();
      var response = await getUmfPayment(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.umfPayObj = response.body;
        this.kycModel = JSON.parse(JSON.stringify(response.body.kyc_model));
        this.form.bankId = this.kycModel.id
        this.checkKyc()
      }
    },
    checkKyc(){
      var obj = this.umfPayObj.kyc_model
      if(obj == null || ( obj.real_name == null && obj.card_size === 0)){
        this.$alert('为了保障您的资金安全，请先进行实名认证和绑定银行卡', {
          confirmButtonText: '确定',
          showClose:false,
          callback: action => {
            this.$router.push({name:'UserVrified',params:{type:3,orderId:obj.order_id,warehouseType:obj.warehouse_type}})
          }
        });
      }
      if(obj.card_size == 0){
        this.$alert('为了保障您的资金安全，请先绑定银行卡', {
          confirmButtonText: '确定',
          showClose:false,
          callback: action => {
            this.$router.push({name:"UserBankLists",params:{type:6,orderId:obj.order_id,warehouseType:obj.warehouse_type}})
          }
        });
        return ;
      }
    },
    async initKYCInfoList() {
      this.loadingOpen()
      const response = await getKYCInfoList()
      this.loadingStop()
      if (response.head.code == '00') {
        this.KYCInfoList = response.body.get_kycinfo_list
      }
    },
    async onSubmit(){
      if(this.umfPayObj.pay_amount != null && this.umfPayObj.pay_amount > 350000){
        this.$alert('已超出支付渠道交易金额上限', {
          confirmButtonText: '确定',
          showClose:false,
          callback: action => {
            this.go('/user/order')
          }
        });
        return false;
      }
      if(!this.checkForm()){
        return false;
      }
      if(!this.kycModel.sms_code || this.kycModel.sms_code == null){
        this.$notify({
          message: '请输入手机验证码',
          type: 'warning'
        });
        return false;
      }
      var bank_type = ''
      if(this.kycModel.bank_card_type == 'C'){
        bank_type = 'CREDIT_CARD'
      }else if(this.kycModel.bank_card_type == 'D'){
        bank_type = 'DEBIT_CARD'
      }
      const params = {
        bank: this.kycModel.bank_code,
        bank_card: this.kycModel.bank_account,
        bank_type: bank_type,
        card_type: this.kycModel.card_type,
        citizen_id_number: this.kycModel.card_number,
        cvv2: this.kycModel.cvv2 || null,
        id: this.kycModel.order_id,
        mobile: this.kycModel.mobile,
        name: this.kycModel.bank_name,
        payer_name: this.kycModel.real_name,
        sms_code: this.kycModel.sms_code || '',
        valid_date: this.kycModel.valid_date || null,
      };
      this.loadingOpen();
      var response = await umfExecutePayment(params)
      this.loadingStop();
      if(response.head.code == '00'){
        this.$router.push("/paySuccess");
      }else{
        this.$alert(response.head.message, {
          confirmButtonText: '确定',
          showClose:false,
          callback: action => {
            // this.go('/user/order')
          }
        });

      }
    },
    checkForm(){
      var message = ''
      var btn = true
      if(!this.kycModel.id || this.kycModel.id == null){
        message='请先选择银行卡' ;
        btn = false
      }

      if(!this.kycModel.bank_card_type || this.kycModel.bank_card_type == null){
        message='请选择银行卡类型' ;
        btn = false
      }

      if(!this.kycModel.bank_account || this.kycModel.bank_account == null){
        message='请输入银行卡卡号' ;
        btn = false
      }

      if(!this.kycModel.mobile || this.kycModel.mobile == null){
        message='请输入手机号码' ;
        btn = false
      }
      const phoneReg =/^((\d{11})|^((\d{6,8}))$)$/;
      if(!phoneReg.test(this.kycModel.mobile)){
        message = '手机号码格式不正确' ;
        btn = false
      }

      if(this.kycModel.bank_card_type == 'C'){
        if(!this.kycModel.valid_date || this.kycModel.valid_date == null){
          message='请输入银行卡有效期' ;
          btn = false
        }
        if(!this.kycModel.cvv2 || this.kycModel.cvv2 == null){
          message='请输入cvv2' ;
          btn = false
        }
      }

      if(!btn){
        this.$notify({
          message: message,
          type: 'warning'
        });
      }
      return btn
    },
    async getTime(){
      const params = {
        key:'sms.code.re-obtain.time.interval'
      };
      this.loadingOpen();
      var response = await getSysConfig(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.time = parseInt(response.body.value);
      }
    },
    changeBank(value){
      this.getUmfPayment()
    },
    bankCardTypeFormat(value){
      if (value == 'C'){
        return '信用卡';
      }else if (value == 'D'){
        return '借记卡';
      }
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
    async sendCode(){
      if(!this.checkForm()){
        return false;
      }
      var bank_type = ''
      if(this.kycModel.bank_card_type == 'C'){
        bank_type = 'CREDIT_CARD'
      }else if(this.kycModel.bank_card_type == 'D'){
        bank_type = 'DEBIT_CARD'
      }
      const params = {
        bank: this.kycModel.bank_code,
        bank_card: this.kycModel.bank_account,
        bank_type: bank_type,
        card_type: this.kycModel.card_type,
        citizen_id_number: this.kycModel.card_number,
        cvv2: this.kycModel.cvv2 || null,
        id: this.kycModel.order_id,
        mobile: this.kycModel.mobile,
        name: this.kycModel.bank_name,
        payer_name: this.kycModel.real_name,
        sms_code: this.kycModel.sms_code || '',
        valid_date: this.kycModel.valid_date || null,
      };

      this.loadingOpen();
      var response = await sendUmfSmsCode(params)
      this.loadingStop();
      if(response.head.code == "00"){
        this.$notify({
          message: '验证码发送成功',
          type: 'success'
        });
        this.countDown();
      }else{
        this.$alert(response.head.message, {
          confirmButtonText: '确定',
          showClose:false,
          callback: action => {
            // this.go('/user/order')
          }
        });
      }

    },
    countDown() {
      const TIME_COUNT = this.time
      if (!this.verifyCode.timer) {
        this.verifyCode.count = TIME_COUNT
        this.verifyCode.show = false
        this.verifyCode.timer = setInterval(() => {
          if (this.verifyCode.count > 0 && this.verifyCode.count <= TIME_COUNT) {
            this.verifyCode.count--
          } else {
            this.verifyCode.show = true
            clearInterval(this.verifyCode.timer)
            this.verifyCode.timer = null
          }
        }, 1000)
      }
    },
  },

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.pay::v-deep{
  padding-top: 30px;
  .h1 {
    font-size: 20px;
    color: #000;
    margin-bottom: 15px;
  }
  .pay_div{
    padding: 30px;
    background: #fff;
    border: 1px solid #ddd;
    margin-bottom: 20px;
    .pay_h1{
      font-size: 16px;
      margin-bottom: 15px;
      color: #333;
    }
    .p1{
      font-size: 14px;
      color: #666;
      margin-left: 30px;
      margin-bottom: 10px;
      span{
        width: 110px;
        margin-right: 10px;
      }
      .span2{
        color: $redColor;
      }
    }
    .el-form{
      width: 600px;
    }
  }
}
</style>
