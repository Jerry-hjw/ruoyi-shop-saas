<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="发票"
      left-text=""
      left-arrow
      @click-left="back"
    />
    <div class="order-container">
      <van-form @submit="onSubmit" ref="distributorForm" rules="rules">
        <template>
          <van-cell-group class="verified-list">
            <van-field
              label="发票类型"
              value="电子普通发票"
              input-align="right"
              right-icon="arrow"
              :required=true
              :disabled="invoice.bill_status == 1"
              readonly
            />
            <van-cell
              title="抬头类型"
              :required=true
              v-if="invoice.bill_status != 1" >
              <van-radio-group v-model="invoice.bill_header_type" direction="horizontal" style="float: right;width: 140px">
                <van-radio name="个人">个人</van-radio>
                <van-radio name="企业">企业</van-radio>
              </van-radio-group>
            </van-cell>

            <van-cell
              title="抬头类型"
              style="color:#c8c9cc;"
              :required=true
              v-if="invoice.bill_status == 1">
              <van-radio-group v-model="invoice.bill_header_type" direction="horizontal" :disabled="invoice.bill_status == 1" style="float: right;width: 140px">
                <van-radio name="个人">个人</van-radio>
                <van-radio name="企业">企业</van-radio>
              </van-radio-group>
            </van-cell>


            <van-field
              label="发票抬头"
              v-model.trim="invoice.bill_header_content"
              placeholder="请输入"
              input-align="right"
              :required=true
              :disabled="invoice.bill_status == 1"
            />
            <van-field
              label="手机号码"
              placeholder="请输入"
              input-align="right"
              v-model.trim="invoice.bill_receiver_phone"
              :required=true
              :disabled="invoice.bill_status == 1"
            />
            <van-field
              label="邮箱"
              placeholder="请输入"
              input-align="right"
              v-model.trim="invoice.bill_receiver_email"
              :required=true
              :disabled="invoice.bill_status == 1"
            />
          </van-cell-group>

          <van-cell-group class="verified-list" v-if="invoice.bill_header_type === '企业'">
            <van-field
              label="税号"
              placeholder="请输入"
              input-align="right"
              v-model.trim="invoice.bill_tax"
              :required=true
              :disabled="invoice.bill_status == 1"
            />
            <van-field
              label="开户银行"
              placeholder="请输入"
              v-model.trim="invoice.bill_deposit_bank"
              input-align="right"
              :disabled="invoice.bill_status == 1"
            />
            <van-field
              label="银行账号"
              placeholder="请输入"
              v-model.trim="invoice.bill_deposit_account"
              input-align="right"
              :disabled="invoice.bill_status == 1"
            />
            <van-field
              label="企业地址"
              placeholder="请输入"
              v-model.trim="invoice.bill_enterprise_address"
              input-align="right"
              :disabled="invoice.bill_status == 1"
            />
            <van-field
              label="企业电话"
              placeholder="请输入"
              v-model.trim="invoice.bill_enterprise_telephone"
              input-align="right"
              :disabled="invoice.bill_status == 1"
            />
          </van-cell-group>
        </template>

        <div class="cart-footer flexContainer flexCenter">
          <div class="cart-btn" @click="onSubmit" v-if="billStatus != 1">开票</div>
          <div class="cart-btn" @click="onEdit" v-if="invoice.bill_status == 0 && billStatus == 1">修改发票</div>
<!--          <div class="cart-btn" @click="onEdit" v-if="invoice.bill_status == 1 && billStatus == 1">查看发票</div>-->
        </div>
      </van-form>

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
      <van-popup
        v-model="show2"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns2"
          @cancel="show2 = false"
          @confirm="onConfirm2"
        />
      </van-popup>
      <van-popup
        v-model="show3"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns3"
          @cancel="show3 = false"
          @confirm="onConfirm3"
        />
      </van-popup>
      <van-popup
        v-model="show4"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns4"
          @cancel="show4 = false"
          @confirm="onConfirm4"
        />
      </van-popup>
      <van-popup
        v-model="show5"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns5"
          @cancel="show5 = false"
          @confirm="onConfirm5"
        />
      </van-popup>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import { addKYCInfo, getKYCInfo, modifyKYCInfo } from "@/api/shop/verified";
  import { saveInvoice,editInvoice,getInvoice } from "@/api/shop/takeInvoice"
  import {getImgUrl,getApiServerUrl,} from "@/api/api";
  import  {uploadPic,saveDistributor,getDistributor} from "@/api/shop/distributor"
  import {Notify} from "vant";

  export default {

    name: 'verifiedEdit',

    mixins: [],

    components: {
    },

    props: {},

    data() {
      return {
        billStatus: 0,
        certificatesPicFileList: [],
        identityPicPositivePicFileList: [],
        identityPicNegativePicFileList: [],
        invoice: {
          id: null,
          bill_type: 1,
          bill_header_type: "个人",
          bill_header_content: null,
          bill_receiver_phone: null,
          bill_receiver_email: null,
          bill_enterprise_address: null,
          bill_enterprise_telephone:null,
          bill_deposit_bank: null,
          bill_deposit_account: null,
          bill_tax: null
        },
        distributor: {
          id: null,
          distributor_type: null,
          name: null,
          company_type: null,
          certificates_no: null,
          certificates_pic: null,
          contacts_person: null,
          contacts_phone: null,
          email: null,
          identity_pic_positive: null,
          identity_pic_negative: null,
          certificates_type: 1,
          audit_status: 0
        },
        baseUrl:undefined,
        picUrl:undefined,
        setIconAction:undefined,
        isEdit: false,
        id: null,
        type: '个人',
        companyType: '企业/组织',
        certificatesType: '中国居民身份证',
        verified: {
          real_name: null,
          card_number: null,
          default_selected: 0,
        },
        show: false,
        show2: false,
        show3: false,
        show4: false,
        show5: false,
        columns: ['个人', '企业/组织'],
        columns2: ['身份证', '护照'],
        columns3: ['互联网', '服务'],
        columns4: ['企业/组织', '境外机构'],
        columns5: ['中国居民身份证', '护照','港澳台居民身份证','港澳居民往来大陆通行证',
          '台湾居民往来大陆通行证','外国人永久居留身份证','港澳居民居住证','台湾居民居住证'],
        rules: [{

        }]
      }
    },

    computed: {},

    watch: {},

    created() {
      this.invoice.id = this.$route.params.id;
      getInvoice(this.invoice.id).then(response => {
        console.log("response.data.body:" + JSON.stringify(response.data.body));
        if (response.data.body.bill_type == 1){
          this.invoice = response.data.body;
          this.billStatus = 1;
        }
        console.log("invoice:" + JSON.stringify(this.invoice));
      })
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      afterReadCertificatesPic(res){
        let formData = new FormData();
        formData.append("file",res.file);
        uploadPic(this.setIconAction,formData).then( response => {
          if (!response.data.body.success){
            Notify({type: "warning",message:"上传图片失败!"})
            return;
          }
          this.distributor.certificates_pic = response.data.body.pic_url;
        })
      },
      afterReadIdentityPicPositivePic(res){
        let formData = new FormData();
        formData.append("file",res.file);
        uploadPic(this.setIconAction,formData).then( response => {
          console.log("response:" + JSON.stringify(response));
          if (!response.data.body.success){
            Notify({type: "warning",message:"上传图片失败!"})
            return;
          }
          this.distributor.identity_pic_positive = response.data.body.pic_url;
        })
      },
      afterReadIdentityPicNegativePic(res){
        let formData = new FormData();
        formData.append("file",res.file);
        uploadPic(this.setIconAction,formData).then( response => {
          console.log("response:" + JSON.stringify(response));
          if (!response.data.body.success){
            Notify({type: "warning",message:"上传图片失败!"})
            return;
          }
          this.distributor.identity_pic_negative = response.data.body.pic_url;
        })
      },
      onSubmit(){
        const reg = /^1[3456789]\d{9}$/;
        if (this.invoice.bill_header_content == null){
          Notify({type: "warning",message:"发票抬头不能为空"});
          return false;
        }
        if(this.invoice.bill_receiver_phone == null){
          Notify({type: "warning",message:"手机号码不能为空"});
          return false;
        }
        if (!reg.test(this.invoice.bill_receiver_phone)){
          Notify({type: "warning",message:"手机号码格式不正确"});
          return false;
        }
        if(this.invoice.bill_receiver_email == null){
          Notify({type: "warning",message:"邮箱不能为空"});
          return false;
        }
        const emailReg =  new RegExp("^[a-z0-9]+([._\\-]*[a-z0-9])*@([a-z0-9]+[-a-z0-9]*[a-z0-9]+.){1,63}[a-z0-9]+$");
        if (!emailReg.test(this.invoice.bill_receiver_email)){
          Notify({type: "warning",message:"邮箱格式不正确"});
          return false;
        }
        if(this.invoice.bill_header_type === '个人'){
          this.invoice.bill_tax = null;
          this.invoice.bill_deposit_bank = null;
          this.invoice.bill_deposit_account = null;
          this.invoice.bill_enterprise_address = null;
          this.invoice.bill_enterprise_telephone = null;
        }else {
          if (this.invoice.bill_tax == null){
            Notify({type: "warning",message:"税号不能为空"});
            return false;
          }
        }
        console.log("invoice:" + JSON.stringify(this.invoice));
        saveInvoice(this.invoice).then(response => {
          if (response.data.body.success){
            Notify({type: "success",message:"开发票成功!"})
            this.$router.back();
          }else {
            Notify({type: "success",message:"开发票失败!"})
            this.$router.back();
          }
        })
      },
      onEdit(){
        const reg = /^1[3456789]\d{9}$/;
        if (this.invoice.bill_header_content == null){
          Notify({type: "warning",message:"发票抬头不能为空"});
          return false;
        }

        if(this.invoice.bill_receiver_phone == null){
          Notify({type: "warning",message:"手机号码不能为空"});
          return false;
        }
        if (!reg.test(this.invoice.bill_receiver_phone)){
          Notify({type: "warning",message:"手机号码格式不正确"});
          return false;
        }
        if(this.invoice.bill_receiver_email == null){
          Notify({type: "warning",message:"邮箱不能为空"});
          return false;
        }
        const emailReg =  new RegExp("^[a-z0-9]+([._\\-]*[a-z0-9])*@([a-z0-9]+[-a-z0-9]*[a-z0-9]+.){1,63}[a-z0-9]+$");
        if (!emailReg.test(this.invoice.bill_receiver_email)){
          Notify({type: "warning",message:"邮箱格式不正确"});
          return false;
        }
        if(this.invoice.bill_header_type === '个人'){
          this.invoice.bill_tax = null;
          this.invoice.bill_deposit_bank = null;
          this.invoice.bill_deposit_account = null;
          this.invoice.bill_enterprise_address = null;
          this.invoice.bill_enterprise_telephone = null;
        }else {
          if (this.invoice.bill_tax == null){
            Notify({type: "warning",message:"税号不能为空"});
            return false;
          }
        }
        console.log("invoice:" + JSON.stringify(this.invoice));
        editInvoice(this.invoice).then(response => {
          if (response.data.body.success){
            Notify({type: "success",message:"修改发票成功!"})
            this.$router.back();
          }else {
            Notify({type: "success",message:"修改发票失败!"})
            this.$router.back();
          }
        })
      },
      beforeRead(file) {
        if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
          Notify({type: 'warning', message: "上传文件必须是jpg或png格式"});
          return false;
        }
        return true;
      },
      back() {
        this.$router.back()
      },
      onSave(contactInfo) {

      },
      onDelete(contactInfo) {

      },
      onOversize(file) {
        Notify({type: 'warning', message: "上传文件的大小不能超过500KB"});
        return false;
      },
      onConfirm(value, index) {
        this.type = value
        this.show = false
      },
      onConfirm2(value, index) {
        this.show2 = false
      },
      onConfirm3(value, index) {
        this.show3 = false
      },
      onConfirm4(value, index) {
        this.companyType = value;
        this.show4 = false
      },
      onConfirm5(value, index) {
        this.certificatesType = value;
        this.show5 = false
      },
      typeE() {
        this.show = true
      },
      typeE4() {
        this.show4 = true
      },
      typeE5() {
        this.show5 = true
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
    margin: 15px 0;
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
  .verified-btn {
    padding: 32px 0px;
    /deep/ .van-button {
      background: @red-color4;
      color: #fff;
    }
  }
  .verified-container {
    border-radius: 8px;
    overflow: hidden;
  }
  .verified-list {
    margin-bottom: 10px;
    border-radius: 0px;
    overflow: hidden;
  }
  .upload-container {
    background: #fff;
    padding: 10px 16px;
  }
  .upload-container-list {
    text-align: center;
  }

  @media screen and (max-width: 320px) {
    .cart-btn {
    }
  }
</style>

