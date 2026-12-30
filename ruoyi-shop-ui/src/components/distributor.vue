<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="分销商申请"
      left-text=""
      left-arrow
      @click-left="back"
    />
    <div class="order-container">
      <van-form @submit="onSubmit" ref="distributorForm" rules="rules">
        <template v-if="type === '个人'">
          <van-cell-group class="verified-list">
            <van-field
              label="分销商类型"
              value="个人"
              input-align="right"
              right-icon="arrow"
              :required=true
              readonly
              @click="typeE"
            />
            <van-field
              label="姓名"
              v-model="distributor.name"
              placeholder="请输入"
              input-align="right"
              :required=true
            />
            <van-field
              label="证件类型"
              v-model="certificatesType"
              input-align="right"
              right-icon="arrow"
              readonly
              :required=true
              @click="typeE5"
            />
            <van-field
              label="证件号码"
              placeholder="请输入"
              input-align="right"
              v-model="distributor.certificates_no"
              :required=true
            />
          </van-cell-group>
          <van-cell-group class="verified-list">
            <van-cell
              value="上传证件照片"
              :required=true
            />
            <div class="flexContainer flexBetween upload-container">
              <div class="flexAuto  upload-container-list">
                <van-uploader
                  :max-size=fileMaxSize
                  @oversize="onOversize"
                  v-model="identityPicPositivePicFileList"
                  :before-read="beforeRead"
                  :after-read="afterReadIdentityPicPositivePic"
                  max-count="1"
                />
                <div>上传证件正面</div>
              </div>
              <div class="flexAuto  upload-container-list">
                <van-uploader
                  :max-size=fileMaxSize
                  @oversize="onOversize"
                  v-model="identityPicNegativePicFileList"
                  :before-read="beforeRead"
                  :after-read="afterReadIdentityPicNegativePic"
                  max-count="1"
                />
                <div>上传证件反面</div>
              </div>
            </div>
          </van-cell-group>
          <van-field
            label="联系电话"
            placeholder="请输入"
            v-model="distributor.contacts_phone"
            input-align="right"
            :required=true
          />
          <van-cell-group class="verified-list">
            <van-field
              label="邮箱"
              placeholder="请输入"
              v-model="distributor.email"
              input-align="right"
            />
          </van-cell-group>

          <div>
            <div>
              <span style="margin-left: 12px">提现账号</span>
            </div>
            <div>
              <span style="color: #999;margin-left: 12px">必须与申请分销商的姓名相同</span>
            </div>
          </div>
          <van-cell-group class="verified-list">
            <van-field
              label="所属银行"
              placeholder="请输入"
              v-model.trim="distributor.bank_name"
              input-align="right"
              :required=true
            />
            <van-field
              label="卡号"
              placeholder="请输入"
              v-model.trim="distributor.account_no"
              input-align="right"
              :required=true
            />
            <van-field
              label="持卡人姓名"
              placeholder="请输入"
              v-model.trim="distributor.account_name"
              input-align="right"
              :required=true
            />
          </van-cell-group>
        </template>
        <template v-else>
          <van-cell-group class="verified-list">
            <van-field
              label="分销商类型"
              value="企业/组织"
              input-align="right"
              right-icon="arrow"
              :required=true
              readonly
              @click="typeE"
            />
            <van-field
              label="单位名称"
              v-model="distributor.name"
              placeholder="请输入"
              input-align="right"
              :required=true
            />
            <van-field
              label="单位性质"
              :value="companyType"
              placeholder="请输入"
              input-align="right"
              right-icon="arrow"
              :required=true
              @click="typeE4"
              readonly
            />
            <van-field
              label="证件号码"
              placeholder="请输入"
              v-model="distributor.certificates_no"
              input-align="right"
              :required=true
            />
          </van-cell-group>
          <van-cell-group class="verified-list">
            <van-cell
              value="上传证件照片"
              :required=true
            />
            <div class="flexContainer flexBetween upload-container">
              <div class="flexAuto  upload-container-list">
                <van-uploader
                  :max-size=fileMaxSize
                  @oversize="onOversize"
                  v-model="certificatesPicFileList"
                  :before-read="beforeRead"
                  :after-read="afterReadCertificatesPic"
                  max-count="1"
                ></van-uploader>
                <div>上传证件</div>
              </div>
            </div>
          </van-cell-group>
          <van-cell-group class="verified-list">
            <van-field
              label="联系人"
              placeholder="请输入"
              v-model="distributor.contacts_person"
              input-align="right"
              :required=true
            />
            <van-field
              label="联系电话"
              placeholder="请输入"
              v-model="distributor.contacts_phone"
              input-align="right"
              :required=true
            />
            <van-field
              label="邮箱"
              placeholder="请输入"
              v-model="distributor.email"
              input-align="right"
            />
          </van-cell-group>

          <div>
            <div>
              <span style="margin-left: 12px">提现账号</span>
            </div>
            <div>
              <span style="color: #999;margin-left: 12px">必须与申请分销商的姓名相同</span>
            </div>
          </div>
          <van-cell-group class="verified-list">
            <van-field
              label="所属银行"
              placeholder="请输入"
              v-model.trim="distributor.bank_name"
              input-align="right"
              :required=true
            />
            <van-field
              label="卡号"
              placeholder="请输入"
              v-model.trim="distributor.account_no"
              input-align="right"
              :required=true
            />
            <van-field
              label="持卡人姓名"
              placeholder="请输入"
              v-model.trim="distributor.account_name"
              input-align="right"
              :required=true
            />
          </van-cell-group>
        </template>

        <div class="other" style="margin-left: 12px">
          <div class="otder-privacy">
            <van-row>
              <van-col span="4">
                <van-checkbox v-model="isApproveProtocol" checked-color="#ee0a24">同意</van-checkbox>
              </van-col>
              <van-col span="10" style="width: 200px !important;">
                <span @click="goProtocol('distributor.rules.content')"><b>阅读并接受《分销商条款》</b></span>
              </van-col>
            </van-row>
          </div>
        </div>

        <div class="cart-footer flexContainer flexCenter">
          <div class="cart-btn" @click="onSubmit" v-if="!isSubmit">{{(type == '企业/组织' && certificatesPicSave) || (type == '个人' && identityPicPositivePicSave && identityPicNegativePicSave) ? "申请" : "图片正在上传中.."}}</div>
          <div class="cart-btn" v-if="isSubmit">{{(type == '企业/组织' && certificatesPicSave) || (type == '个人' && identityPicPositivePicSave && identityPicNegativePicSave) ? "申请" : "图片正在上传中.."}}</div>
        </div>
      </van-form>

      <van-popup
        v-model="show"
        round
        position="bottom"
      >
        <van-picker
          ref="picker1"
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
          ref="picker2"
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
          ref="picker3"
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
          ref="picker4"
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
          ref="picker5"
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
  import {getImgUrl,getApiServerUrl,} from "@/api/api";
  import  {uploadPic,saveDistributor,getDistributor} from "@/api/shop/distributor"
  import {Notify} from "vant";
  import {getSysConfig} from "@/api/shop/common";
  import Compressor from "compressorjs";

  export default {

    name: 'verifiedEdit',

    mixins: [],

    components: {
    },

    props: {},

    activated() {
      if (!this.$route.meta.isUseCache) {
        // 清空原有数据
        this.distributor.distributor_type = null;
        this.distributor.name = null;
        this.distributor.company_type = null;
        this.distributor.certificates_no  = null;
        this.distributor.certificates_pic = null;
        this.distributor.contacts_person = null;
        this.distributor.contacts_phone = null;
        this.distributor.email = null;
        this.distributor.identity_pic_positive = null;
        this.distributor.identity_pic_negative = null;
        this.type = '个人';
        this.companyType = '企业/组织';
        this.distributor.bank_name = null;
        this.distributor.account_no = null;
        this.distributor.account_name = null;
        this.certificatesPicFileList = [];
        this.identityPicPositivePicFileList = [];
        this.identityPicNegativePicFileList = [];
        this.isApproveProtocol = false;
      }
    },

    data() {
      return {
        isSubmit: false,
        certificatesPicSave: true,
        identityPicPositivePicSave: true,
        identityPicNegativePicSave: true,
        isApproveProtocol: false,
        certificatesPicFileList: [],
        identityPicPositivePicFileList: [],
        identityPicNegativePicFileList: [],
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
          audit_status: 0,
          bank_name: null,
          account_no: null,
          account_name: null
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

        }],
        fileMaxSize: 500 * 1024,
        fileNameMaxLength:100
      }
    },

    computed: {},

    watch: {},

    created() {
      this.baseUrl = getApiServerUrl();
      this.picUrl = getImgUrl();
      this.setIconAction = this.baseUrl + "/distributor/savePic";
      this.getFileMaxSize("file.max.size");
      this.getFileNameMaxLength("file.name.max.length");
      getDistributor().then(response => {
        if (response.data.body.id){
          const body = response.data.body;
          this.distributor.id = body.id;
          this.distributor.distributor_type = body.distributor_type;
          this.distributor.name = body.name;
          this.distributor.company_type = body.company_type;
          this.distributor.certificates_no = body.certificates_no;
          this.distributor.certificates_pic = body.certificates_pic;
          this.distributor.contacts_person = body.contacts_person;
          this.distributor.contacts_phone = body.contacts_phone;
          this.distributor.email = body.email;
          this.distributor.identity_pic_positive = body.identity_pic_positive;
          this.distributor.identity_pic_negative = body.identity_pic_negative;
          this.distributor.certificates_type = body.certificates_type;
          this.distributor.audit_status = body.audit_status
          if (this.distributor.distributor_type == 0){
            this.type = this.column[1];
          }else {
            this.type = this.column[0];
          }
          if (this.distributor.company_type == 0){
            this.companyType = this.columns4[0];
          }else {
            this.companyType = this.columns4[1];
          }
          this.certificatesPicFileList[0] = {url: this.picUrl + this.distributor.certificates_pic}
          this.identityPicPositivePicFileList[0] = {url: this.picUrl + this.distributor.identity_pic_positive}
          this.identityPicNegativePicFileList[0] = {url: this.picUrl + this.distributor.identity_pic_negative}
        }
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


      goProtocol(obj) {
        this.$router.push({ name: 'protocol', query: {contentType : obj}})
      },
      afterReadCertificatesPic(res){
        // let formData = new FormData();
        // formData.append("file",res.file);
        // uploadPic(this.setIconAction,formData).then( response => {
        //   if (!response.data.body.success){
        //     Notify({type: "warning",message:"上传图片失败!"})
        //     return;
        //   }
        //   this.distributor.certificates_pic = response.data.body.pic_url;
        // })
        const url = this.setIconAction;
        const that = this;
        that.certificatesPicSave = false;
        new Compressor(res.file,{
          quality: 0.4,success(file) {
            let formData = new FormData();
            formData.append("file",file,file.name);
            uploadPic(url,formData).then( response => {
              if (!response.data.body.success){
                Notify({type: "warning",message:"上传图片失败!"})
                return;
              }
              that.distributor.certificates_pic = response.data.body.pic_url;
              that.certificatesPicSave = true;
            })
          }
        })
      },
      afterReadIdentityPicPositivePic(res){
        // let formData = new FormData();
        // formData.append("file",res.file);
        // uploadPic(this.setIconAction,formData).then( response => {
        //   console.log("response:" + JSON.stringify(response));
        //   if (!response.data.body.success){
        //     Notify({type: "warning",message:"上传图片失败!"})
        //     return;
        //   }
        //   this.distributor.identity_pic_positive = response.data.body.pic_url;
        // })
        const url = this.setIconAction;
        const that = this;
        that.identityPicPositivePicSave = false;
        new Compressor(res.file,{
          quality: 0.4,success(file) {
            let formData = new FormData();
            formData.append("file",file,file.name);
            uploadPic(url,formData).then( response => {
              if (!response.data.body.success){
                Notify({type: "warning",message:"上传图片失败!"})
                return;
              }
              that.distributor.identity_pic_positive = response.data.body.pic_url;
              that.identityPicPositivePicSave = true;
            })
          }
        })
      },
      afterReadIdentityPicNegativePic(res){
        // let formData = new FormData();
        // formData.append("file",res.file);
        // uploadPic(this.setIconAction,formData).then( response => {
        //   console.log("response:" + JSON.stringify(response));
        //   if (!response.data.body.success){
        //     Notify({type: "warning",message:"上传图片失败!"})
        //     return;
        //   }
        //   this.distributor.identity_pic_negative = response.data.body.pic_url;
        // })
        const url = this.setIconAction;
        const that = this;
        that.identityPicNegativePicSave = false;
        console.log(this.identityPicNegativePicSave);
        new Compressor(res.file,{
          quality: 0.4,success(file) {
            let formData = new FormData();
            formData.append("file",file,file.name);
            uploadPic(url,formData).then( response => {
              if (!response.data.body.success){
                Notify({type: "warning",message:"上传图片失败!"})
                return;
              }
              that.distributor.identity_pic_negative = response.data.body.pic_url;
              that.identityPicNegativePicSave = true;
            })
          }
        })
      },
      onSubmit(){
        this.isSubmit = true;

        if((this.type == '企业/组织' && !this.certificatesPicSave) || (this.type == '个人' && !this.identityPicPositivePicSave && !this.readIdentityPicNegativePicSave)){
          Notify({type: "warning", message: "图片正在上传中.."});
          this.isSubmit = false;
          return false;
        }

        if (this.type == this.columns[0] && (this.distributor.name == null || this.distributor.name.trim() == '')) {
          Notify({type: "warning", message: "姓名不能为空"});
          this.isSubmit = false;
          return false;
        }
        if (this.type == this.columns[1] && (this.distributor.name == null || this.distributor.name.trim() == '')) {
          Notify({type: "warning", message: "单位名称不能为空"});
          this.isSubmit = false;
          return false;
        }
        if (this.type == this.columns[0]) {
          if (this.distributor.certificates_no == null || this.distributor.certificates_no.trim() == '') {
            Notify({type: "warning", message: "证件号码不能为空"});
            this.isSubmit = false;
            return false;
          }
          const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
          if (!reg.test(this.distributor.certificates_no) && this.certificatesType == this.columns5[0]) {
            Notify({type: "warning", message: "身份证号码格式不正确"});
            this.isSubmit = false;
            return false;
          }
        }
        if (this.type == this.columns[1] && (this.distributor.certificates_no == null || this.distributor.certificates_no.trim() == '')) {
          Notify({type: "warning", message: "证件号码不能为空"});
          this.isSubmit = false;
          return false;
        }
        if (this.type == this.columns[0]) {
          if (!this.identityPicPositivePicFileList[0]) {
            Notify({type: "warning", message: "人像面不能为空"});
            this.isSubmit = false;
            return false;
          }
          if (!this.identityPicNegativePicFileList[0]) {
            Notify({type: "warning", message: "国微面不能为空"});
            this.isSubmit = false;
            return false;
          }
          if (this.distributor.contacts_phone == null || this.distributor.contacts_phone.trim() == '') {
            Notify({type: "warning", message: "手机号码不能为空"});
            this.isSubmit = false;
            return false;
          }
          if (!Number(this.distributor.contacts_phone) || this.distributor.contacts_phone.indexOf(".") !== -1) {
            Notify({type: "warning", message: "手机号码只能输入数字"});
            this.isSubmit = false;
            return false;
          }
          if (this.distributor.contacts_phone.length < 8 || this.distributor.contacts_phone.length > 20) {
            Notify({type: "warning", message: "手机号码长度应为8~20，并且只能输入数字"});
            this.isSubmit = false;
            return false;
          }
        }
        if (this.type == this.columns[1]) {
          if (!this.certificatesPicFileList[0]) {
            Notify({type: "warning", message: "证件不能为空"});
            this.isSubmit = false;
            return false;
          }
          if (this.distributor.contacts_person == null || this.distributor.contacts_person.trim() == '') {
            Notify({type: "warning", message: "联系人不能为空"});
            this.isSubmit = false;
            return false;
          }
          if (this.distributor.contacts_phone == null || this.distributor.contacts_phone.trim() == '') {
            Notify({type: "warning", message: "手机号码不能为空"});
            this.isSubmit = false;
            return false;
          }
          const reg = /^1[3456789]\d{9}$/;
          if (!reg.test(this.distributor.contacts_phone)) {
            Notify({type: "warning", message: "手机号码格式不正确"});
            this.isSubmit = false;
            return false;
          }
        }
        // if(this.distributor.email == null || this.distributor.email.trim() == ''){
        //   Notify({type: "warning",message:"邮箱不能为空"});
        //   return false;
        // }
        // const reg =  new RegExp("^[a-z0-9]+([._\\-]*[a-z0-9])*@([a-z0-9]+[-a-z0-9]*[a-z0-9]+.){1,63}[a-z0-9]+$");
        // if (!reg.test(this.distributor.email)){
        //   Notify({type: "warning",message:"邮箱格式不正确"});
        //   return false;
        // }

        if (this.isApproveProtocol === false) {
          Notify({type: "warning", message: "您未同意分销商条款"});
          this.isSubmit = false;
          return false;
        }

        if (this.distributor.bank_name == null || this.distributor.bank_name.trim() == ''){
          Notify({type: "warning", message: "所属银行不能为空"});
          this.isSubmit = false;
          return false;
        }

        if (this.distributor.account_no == null || this.distributor.account_no.trim() == ''){
          Notify({type: "warning", message: "卡号不能为空"});
          this.isSubmit = false;
          return false;
        }

        if (this.distributor.account_name == null || this.distributor.account_name.trim() == ''){
          Notify({type: "warning", message: "持卡人不能为空"});
          this.isSubmit = false;
          return false;
        }

        if (this.type == this.columns[0] && this.distributor.account_name != this.distributor.name){
          Notify({type: "warning", message: "持卡人姓名必须与申请分销商的姓名相同"});
          this.isSubmit = false;
          return false;
        }


        if (this.type == this.columns[1]) {
          this.distributor.distributor_type = 0;
          if (this.companyType == this.columns4[0]) {
            this.distributor.company_type = 0;
          } else {
            this.distributor.company_type = 1;
          }
          this.distributor.certificates_type = 0;
        } else {
          this.distributor.distributor_type = 1;
          this.distributor.contacts_person = null;
          // this.distributor.contacts_phone = null;
          this.distributor.company_type = null;
          if (this.certificatesType == this.columns5[0]) {
            this.distributor.certificates_type = 1;
          } else if (this.certificatesType == this.columns5[1]) {
            this.distributor.certificates_type = 2;
          } else if (this.certificatesType == this.columns5[2]) {
            this.distributor.certificates_type = 3;
          } else if (this.certificatesType == this.columns5[3]) {
            this.distributor.certificates_type = 4;
          } else if (this.certificatesType == this.columns5[4]) {
            this.distributor.certificates_type = 5;
          } else if (this.certificatesType == this.columns5[5]) {
            this.distributor.certificates_type = 6;
          } else if (this.certificatesType == this.columns5[6]) {
            this.distributor.certificates_type = 7;
          } else {
            this.distributor.certificates_type = 8;
          }

        }
        saveDistributor(this.distributor).then(response => {
          if (response.data.body.success) {
            Notify({type: "success", message: "分销商申请成功!"})
            this.$router.back();
            this.isSubmit = false;
          } else {
            Notify({type: "success", message: "分销商申请失败!"})
            this.$router.back();
            this.isSubmit = false;
          }
        })
      },
      beforeRead(file) {
        if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
          Notify({type: 'warning', message: "上传文件必须是jpg或png格式"});
          return false;
        }
        if(file.name.length > this.fileNameMaxLength){
          Notify({type: 'warning', message: "上传文件名字不能超出"+this.fileNameMaxLength+"个字"});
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
        Notify({type: 'warning', message: "上传文件的大小不能超过"+this.fileMaxSize / 1024 / 1000 +"M"});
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
      },
      getFileMaxSize(value){
        getSysConfig({key:value}).then( response => {
          this.fileMaxSize = parseInt(response.body.value) * 1024 * 1000;
        })
      },
      getFileNameMaxLength(value){
        getSysConfig({key:value}).then( response => {
          this.fileNameMaxLength = parseInt(response.body.value);
        })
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

  .other {
    text-align: center;

    .other-img {
      cursor: pointer;
      padding: 10px 0 25px;

      & img {
        width: 30px;
        margin: 0 10px;
      }
    }

    .otder-privacy {
      span {
        text-decoration: underline;
      }
    }
  }
</style>

