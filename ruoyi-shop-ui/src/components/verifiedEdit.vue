<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title="添加银行卡信息"
      left-text="" left-arrow @click-left="back"
    />
    <div class="order-container">
      <span style="color: #f5575e">*为了您的资金安全，您绑定的银行卡必须与您的实名信息一致。</span>
    </div>
    <div class="order-container">
      <van-form @submit="onSubmit">

        <!--        <van-cell-group class="verified-list">-->
        <!--          <van-field-->
        <!--            v-model.trim="verified.real_name"-->
        <!--            label="真实姓名"-->
        <!--            placeholder="请输入您的真实姓名"-->
        <!--            :required=true-->
        <!--          />-->
        <!--        </van-cell-group>-->
        <!--        <van-cell-group class="verified-list">-->
        <!--          <van-field-->
        <!--            v-model.trim="verified.card_number"-->
        <!--            label="身份证号"-->
        <!--            placeholder="请输入您的身份证号码"-->
        <!--            :required=true-->
        <!--          />-->
        <!--        </van-cell-group>-->

        <!--      <van-cell-group class="verified-list">-->
        <!--        <van-field-->
        <!--          v-model="verified.default_selected"-->
        <!--          label="手机号码"-->
        <!--          placeholder="请输入您的手机号码"-->
        <!--        />-->
        <!--      </van-cell-group>-->

        <!--              <div>-->
        <!--                <van-cell-group>-->
        <!--                  <van-cell value="上传身份证照片" :required=true-->
        <!--                  />-->
        <!--                  <div class="flexContainer flexBetween upload-container">-->
        <!--                    <div class="flexAuto  upload-container-list">-->
        <!--                      <van-uploader :max-size=fileMaxSize-->
        <!--                                    @oversize="onOversize"-->
        <!--                                    v-model="identityPicPositivePicFileList"-->
        <!--                                    :before-read="beforeRead"-->
        <!--                                    :after-read="afterReadIdentityPicPositivePic"-->
        <!--                                    max-count="1"  />-->
        <!--                      <div>上传人像面</div>-->
        <!--                    </div>-->
        <!--                    <div class="flexAuto  upload-container-list">-->
        <!--                      <van-uploader :max-size=fileMaxSize-->
        <!--                                    @oversize="onOversize"-->
        <!--                                    v-model="identityPicNegativePicFileList"-->
        <!--                                    :before-read="beforeRead"-->
        <!--                                    :after-read="afterReadIdentityPicNegativePic"-->
        <!--                                    max-count="1"  />-->
        <!--                      <div>上传国微面</div>-->
        <!--                    </div>-->
        <!--                  </div>-->
        <!--                </van-cell-group>-->
        <!--              </div>-->
        <van-cell-group class="verified-list">
          <van-field
            label="银行类型"
            v-model="bankType"
            input-align="right"
            right-icon="arrow"
            readonly
            :required=true
            @click="typeE6"
          />
          <template v-if="platformType === 'CN'">
          <van-field
            readonly
            clickable
            :value="verified.bank_card_type_name"
            label="银行卡类型"
            placeholder="点击选择银行卡类型"
            input-align="right"
            @click="showBankType = true"
            :required=true
            v-if="bankType === '中国境内发卡行'"
          />
          <van-field
            readonly
            clickable
            :value="verified.bank_card_type_name"
            label="银行卡类型"
            placeholder="点击选择银行卡类型"
            @click="showBankType = true"
            :required=true
            input-align="right"
            v-if="bankType === '境外发卡行'"
          />
          <van-field
            v-if="bankType === '中国境内发卡行'"
            v-model.trim="verified.bank_name"
            label="银行名称"
            placeholder="请输入银行名称"
            input-align="right"
            readonly
            :required=true
            @click="showBankClick"
          />
          <van-field
            v-if="bankType === '境外发卡行'"
            v-model.trim="verified.bank_name"
            label="银行名称"
            placeholder="请输入银行名称"
            input-align="right"
            :required=true
          />
          </template>
          <van-field
            label="银行卡号"
            placeholder="请输入您的银行卡号"
            v-model.trim="verified.bank_account"
            input-align="right"
            :required=true
            @keyup="verificationBank"
          />
          <van-field
            readonly
            label="持卡人姓名"
            :placeholder="verified.real_name"
            input-align="right"
            :required=true
          />
          <van-field
            label="证件类型"
            :placeholder="certificatesType"
            input-align="right"
            readonly
            :required=true
            v-if="bankType === '中国境内发卡行'"
          />
          <van-field
            label="证件类型"
            :placeholder="certificatesType"
            input-align="right"
            readonly
            :required=true
            v-if="bankType === '境外发卡行'"
          />
          <van-field
            label="证件号码"
            :placeholder="verified.card_number"
            input-align="right"
            :required=true
            readonly
          />
        </van-cell-group>
        <!--        <div class="other" style="margin-left: 12px">-->
        <!--          <div class="otder-privacy">-->
        <!--            <van-row>-->
        <!--              <van-col span="4">-->
        <!--                <van-checkbox v-model="isApproveProtocol" checked-color="#ee0a24">同意</van-checkbox>-->
        <!--              </van-col>-->
        <!--              <van-col span="10" style="width: 200px !important;">-->
        <!--                <span @click="goProtocol('personal.information.authorization')"><b>阅读并接受《个人信息授权书》</b></span>-->
        <!--              </van-col>-->
        <!--            </van-row>-->
        <!--          </div>-->
        <!--        </div>-->
        <div>
          <span style="color: #969799" v-if="bankType === '境外发卡行'">境外发卡行请先输入银行卡号。</span>
        </div>
        <div>
          <span style="color: #969799;margin-top: 10px">如果您的银行卡验证不成功，请确认您的身份证件信息是否准确。如需修改请前往</span>
          <span style="color: red; text-decoration: underline;" @click="toVerifiedPartEdit">实名认证</span>
        </div>
        <div class="verified-btn">
          <van-button
            block
            style="margin-bottom: 10px"
            @click="onSubmit"
          >保存</van-button>
        </div>
      </van-form>
    </div>
    <van-popup
      v-model="show5"
      round
      position="bottom"
    >
      <van-picker
        ref="picker5"
        show-toolbar
        :columns="columns5"
        value-key="name"
        @cancel="show5 = false"
        @confirm="onConfirm5"
      />
    </van-popup>

    <van-popup
      v-model="show7"
      round
      position="bottom"
    >
      <van-picker
        ref="picker5"
        show-toolbar
        :columns="columns7"
        value-key="name"
        @cancel="show7 = false"
        @confirm="onConfirm7"
      />
    </van-popup>

    <van-popup
      v-model="show6"
      round
      position="bottom"
    >
      <van-picker
        ref="picker5"
        show-toolbar
        :columns="columns6"
        @cancel="show6 = false"
        @confirm="onConfirm6"
      />
    </van-popup>
    <van-popup v-model="showBank" position="bottom">
      <van-picker
        show-toolbar
        :columns="showBankColumns"
        value-key="name"
        @confirm="onBankConfirm"
        @cancel="showBank = false"
      />
    </van-popup>
    <van-popup v-model="showBankType" position="bottom">
      <van-picker
        show-toolbar
        :columns="showBankTypeColumns"
        value-key="name"
        @confirm="onBankTypeConfirm"
        @cancel="showBankType = false"
      />
    </van-popup>

    <van-dialog v-model="showBankName" title="" show-cancel-button @cancel="eliminate">
      <van-cell-group>
        <van-field
          v-model.trim="verified.bank_name"
          label="银行名称"
          placeholder="请输入银行名称"
          input-align="right"
          :required=true
        />
      </van-cell-group>
    </van-dialog>
  </div>
</template>

<script>
import {getCurrency,getPlatFormType} from "@/api/api";
import {addKYCInfo, getKYCInfo, modifyKYCInfo,getBankInfo,getBankCardBin,getKYCInfoList,verificationBankCard} from "@/api/shop/verified";
import {getImgUrl,getApiServerUrl,} from "@/api/api";
import  {uploadPic} from "@/api/shop/distributor"
import {Dialog, Notify} from "vant";
import {getSysConfig} from "@/api/shop/common";
import { getMemberProfile } from "@/api/shop/personal"

export default {

  name: 'verifiedEdit',

  mixins: [],

  components: {
  },

  props: {},

  // activated() {
  //   if (!this.$route.meta.isUseCache) {
  //     // 清空原有数据
  //     this.certificatesType = '身份证';
  //     this.verified.account_no = null;
  //     this.verified.card_number = null;
  //     this.verified.real_name = null;
  //     this.verified.certificates_type = 0;
  //     this.isApproveProtocol = false;
  //   }
  // },

  data() {
    return {
      platformType:getPlatFormType(),
      labelName: '证件号码',
      canSubmit: true,
      memberProfile : {
        memberId : null,
        username : null,
        phone : null,
        gender : null,
        birthday : "未设置",
        head_icon : null,
      },
      showBankName:false,
      userName: null,
      bankCard: null,
      idCard: null,
      cardType:0,
      showBankType: false,
      showBank: false,
      showBankColumns: [],
      showBankColumnsDebit: [],
      showBankColumnsCredit: [],
      isApproveProtocol: false,
      certificatesType: '身份证',
      show5: false,
      bankType: '中国境内发卡行',
      show6: false,
      show7: false,
      setIconAction:undefined,
      baseUrl:undefined,
      picUrl:undefined,
      identityPicPositivePicFileList: [],
      identityPicNegativePicFileList: [],
      isEdit:false,
      id:null,
      type:0,
      verified:{
        real_name:null,
        card_number:null,
        default_selected:0,
        identity_pic_positive: null,
        identity_pic_negative: null,
        bank_type: 0,
        bank_account:null,
        card_type: 0,
        bank_name: null,
        bank_code: null,
        bin_info_id: null,
        bank_info_id: null,
        bank_card_type: null,
      },
      fileMaxSize:500 * 1024,
      columns5: [{name: '身份证',code: 0},{name: '护照',code:1},{name: '港澳台居民身份证',code:2},{name:'港澳居民往来大陆通行证',code:3},{name:'台湾居民往来大陆通行证',code: 4},{name:'外国人永久居留身份证',code:5},{name:'港澳居民居住证',code:6},{name:'台湾居民居住证',code: 7},{name: '内地居民港澳通行证',code: 8}],
      columns6: ['中国境内发卡行','境外发卡行'],
      columns7: [{name: '身份证',code: 0},{name: '护照',code:1},{name:'港澳居民往来大陆通行证',code:3},{name:'台湾居民往来大陆通行证',code: 4},{name: '内地居民港澳通行证',code: 8},{name: '军官证',code: 9},{name: '警官证',code: 10},{name: '士兵证',code: 11}],
      columnsAll: [{name: '身份证',code: 0},{name: '护照',code:1},{name: '港澳台居民身份证',code:2},{name:'港澳居民往来大陆通行证（香港）',code:3},{name:'台湾居民往来大陆通行证',code: 4},{name:'外国人永久居留身份证',code:5},{name:'港澳居民居住证',code:6},{name:'台湾居民居住证',code: 7},{name: '内地居民港澳通行证',code: 8},{name: '军官证',code: 9},{name: '警官证',code: 10},{name: '士兵证',code: 11},{name: '港澳居民来往大陆通行证（澳门）',code: 12}],
      showBankTypeColumns:[{name:'信用卡',code:'C'},{name:'借记卡',code:'D'}],
    }
  },

  computed: {},

  watch: {},

  created() {
    // this.baseUrl = getApiServerUrl();
    // this.picUrl = getImgUrl();
    // this.setIconAction = this.baseUrl + "/distributor/savePic";
    // this.getFileMaxSize("file.max.size");
    // this.initVerified();
    // this.initBankInfo();
  },
  beforeRouteLeave(to, from, next) {
    from.meta.isUseCache = false;
    next();
  },

  activated() {
    this.canSubmit = true;
    this.initBankInfo();
    this.type = this.$route.params.type;
    if (!this.type){
      this.type = this.$route.query.returnType;
    }
    console.log("this.type:" + this.type)
    getMemberProfile().then(response => {
      this.verified.real_name = response.data.body.real_name;
      this.verified.card_number = response.data.body.card_number;
      this.verified.card_type = response.data.body.card_type;
      // if (this.verified.card_type == 3){
      //   this.labelName = '证件号码(H)';
      //   this.verified.card_number = this.verified.card_number.toString().replace("H","");
      // }else if (this.verified.card_type == 12){
      //   this.labelName = '证件号码(M)';
      //   this.verified.card_number = this.verified.card_number.toString().replace("M","");
      // }else {
      //   this.labelName = '证件号码';
      // }
      if (this.verified.bank_type == 0){
        for (let i = 0; i < this.columnsAll.length; i++) {
          if (this.columnsAll[i].code == this.verified.card_type){
            this.certificatesType = this.columnsAll[i].name;
            break;
          }
        }
      }else {
        for (let i = 0; i < this.columnsAll.length; i++) {
          if (this.columnsAll[i].code == this.verified.card_type){
            this.certificatesType = this.columnsAll[i].name;
            break;
          }
        }
      }
    })
    if (!this.$route.meta.isUseCache){
      this.baseUrl = getApiServerUrl();
      this.picUrl = getImgUrl();
      this.setIconAction = this.baseUrl + "/distributor/savePic";
      this.getFileMaxSize("file.max.size");
      this.initVerified();
      this.initBankInfo();
    }
  },

  mounted() {
  },

  destroyed() {
  },
  methods: {
    getCurrencyType(){
      return getCurrency();
    },
    getPlatFormType(){
      return getPlatFormType();
    },

    toVerifiedPartEdit(){
      if(this.type === 2){
        this.$router.push({name: 'verifiedPartEdit',query:{id: this.id},params:{payType:this.$route.params.payType,type:4}})
      }else if(this.type === 5){
        this.$router.push({name:'verifiedPartEdit',params:{type:2,orderId:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else if(this.type === 6){
        this.$router.push({name:'verifiedPartEdit',params:{type:3,orderId:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else{
        this.$router.push({name: 'verifiedPartEdit',query:{type:"addBankCard",id: this.id,returnType:this.type}})
      }
    },
    initMemberProfile() {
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
            this.$router.push("verifiedPartEdit");
            return false;
          })
        }
        that.memberProfile = response.data.body;
        that.memberProfile.head_icon = response.data.body.head_icon;
        this.verified.real_name = that.memberProfile.real_name;
        this.verified.card_number = that.memberProfile.card_number;
        this.verified.card_type = that.memberProfile.card_type;
        if (this.verified.bank_type == 0){
          for (let i = 0; i < this.columnsAll.length; i++) {
            if (this.columnsAll[i].code == this.verified.card_type){
              this.certificatesType = this.columnsAll[i].name;
              break;
            }
          }
        }else {
          for (let i = 0; i < this.columnsAll.length; i++) {
            if (this.columnsAll[i].code == this.verified.card_type){
              this.certificatesType = this.columnsAll[i].name;
              break;
            }
          }
        }
      });
    },
    eliminate(){
      this.verified.bank_name = null;
    },
    onBankTypeConfirm(value) {
      if(this.bankType === '中国境内发卡行' && this.verified.bank_card_type != value.code){
        this.verified.bank_name = null;
        this.verified.bank_info_id = null;
        this.verified.bank_code = null;
      }
      this.verified.bank_card_type = value.code;
      this.verified.bank_card_type_name = value.name;
      this.showBankType = false;
    },
    verificationBank(){
      if (this.bankType === '境外发卡行'){
        getBankCardBin(this.verified.bank_account).then(response => {
          const cardBin = response.body.upop_card_bin_info_model;
          if (cardBin.id){
            const issuingRegion = cardBin.issuing_region;
            if (issuingRegion === '0156'){
              Notify({type: 'warning', message: '您的卡是中国境内卡，请选择中国境内发卡行'});
              return;
            }
            this.verified.bank_name = cardBin.issuer_name;
            this.verified.bank_card_type = cardBin.card_type;
            if (this.verified.bank_card_type === 'D'){
              this.verified.bank_card_type_name = '借记卡';
            }
            if(this.verified.bank_card_type === 'C'){
              this.verified.bank_card_type_name = '信用卡';
            }
            this.verified.bin_info_id = cardBin.id;
            this.verified.bank_code = cardBin.bank_code;
          }else {
            // this.verified.bank_name = null;
            // this.verified.bank_card_type = null;
            // this.verified.bank_card_type_name = null;
            // this.verified.bank_code = null;
          }
        })
      }
    },
    initBankInfo(){
      getBankInfo().then(response => {
        this.showBankColumnsDebit = response.body.bank_info_models_debit
        this.showBankColumnsCredit = response.body.bank_info_models_credit
      })
    },
    onBankConfirm(value) {
      this.verified.bank_name = value.name;
      this.verified.bank_info_id = value.id;
      this.verified.bank_code = value.code;
      this.showBank = false;
    },
    onConfirm5(value, index) {
      this.certificatesType = value.name;
      this.verified.card_type = value.code;
      this.show5 = false
    },
    typeE5() {
      this.show5 = true
    },
    typeE6() {
      this.show6 = true
    },
    typeE7() {
      this.show7 = true
    },
    onConfirm6(value, index) {
      this.bankType = value;
      // if (this.bankType === this.columns6[0]){
      //   this.certificatesType = this.columns5[0].name;
      // }
      // this.certificatesType = this.columns5[0].name;
      this.verified.bank_name = null;

      this.show6 = false
    },
    onConfirm7(value, index) {
      this.certificatesType = value.name;
      this.verified.card_type = value.code;
      this.show7 = false
    },
    afterReadIdentityPicPositivePic(res){
      let formData = new FormData();
      formData.append("file",res.file);
      uploadPic(this.setIconAction,formData).then( response => {
        if (!response.data.body.success){
          Notify({type: "warning",message:"上传图片失败!"})
          return;
        }
        this.verified.identity_pic_positive = response.data.body.pic_url;
      })
    },
    afterReadIdentityPicNegativePic(res){
      let formData = new FormData();
      formData.append("file",res.file);
      uploadPic(this.setIconAction,formData).then( response => {
        if (!response.data.body.success){
          Notify({type: "warning",message:"上传图片失败!"})
          return;
        }
        this.verified.identity_pic_negative = response.data.body.pic_url;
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
      if(this.type === 2){
        this.$router.push({name:'verifiedUmf',params:{payType:this.$route.params.payType}});
      }else if(this.type === 3){
        this.$router.push({name:'verifiedPartEdit',params:{type:2,orderId:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else if(this.type === 4){
        this.$router.push({name:'verifiedPartEdit',params:{type:3,orderId:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else if(this.type === 5 || this.type === 6){
        this.$router.go(-2);
      }else{
        this.$router.push('verified');
      }
    },
    onSave(contactInfo) {
      Toast('保存');
    },
    onDelete(contactInfo) {
      Toast('删除');
    },
    onOversize(file) {
      Notify({type: 'warning', message: "上传文件的大小不能超过"+this.fileMaxSize * 1000 +"KB"});
      return false;
    },
    onSubmit() {
      // if (!this.identityPicPositivePicFileList[0]){
      //   Notify({type: 'warning', message: "上传人像面不能为空"});
      //   return false;
      // }
      // if (!this.identityPicNegativePicFileList[0]){
      //   Notify({type: 'warning', message: "上传国微面不能为空"});
      //   return false;
      // }
      if (!this.canSubmit){
        return false;
      }
      this.canSubmit = false;
      var oldBankType = this.verified.bank_type;
      for (let i = 0; i < this.columns6.length; i++) {
        if (this.bankType === this.columns6[i]){
          this.verified.bank_type = i;
          break;
        }
      }
      // for (let i = 0; i < this.columns5.length; i++) {
      //   if (this.certificatesType === this.columns5[i]){
      //     this.verified.card_type = i
      //   }
      // }
      // if (this.verified.bank_type !== undefined){
      //   Notify({type: "warning",message:"银行类型不能为空"});
      //   return false;
      // }
      if(this.getPlatFormType() === "CN"){
        if (!this.verified.bank_name){
          Notify({type: "warning",message:"银行名称不能为空"});
          this.canSubmit = true;
          return false;
        }
        if (!this.verified.bank_card_type){
          Notify({type: "warning",message:"银行卡类型不能为空"});
          this.canSubmit = true;
          return false;
        }
      }
      if (!this.verified.bank_account){
        Notify({type: "warning",message:"银行卡号不能为空"});
        this.canSubmit = true;
        return false;
      }
      const numberReg = /^[0-9]*$/;
      if (!numberReg.test(this.verified.bank_account)){
        Notify({type: "warning",message:"银行卡号必须为数字"});
        this.canSubmit = true;
        return false;
      }

      if (!this.verified.real_name){
        Notify({type: "warning",message:"持卡人不能为空"});
        this.canSubmit = true;
        return false;
      }
      // const idCardReg = /^[1-9]\d{5}(18|19|([23]\d))\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$)|(^[1-9]\d{5}\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{2}$
      // if (this.verified.card_type !== undefined){
      //   Notify({type: "warning",message:"证件类型不能为空"});
      //   return false;
      // }
      if (!this.verified.card_number){
        Notify({type: "warning",message:"证件号码不能为空"});
        this.canSubmit = true;
        return false;
      }
      // if (!numberReg.test(this.verified.card_number)){
      //   Notify({type: "warning",message:"证件号码必须为数字"});
      //   return false;
      // }
      if (this.verified.bank_type == 0){
        this.verified.bin_info_id = null;
      }
      if (this.verified.bank_type == 1){
        this.verified.bank_info_id = null;
      }
      getKYCInfoList().then(response => {
        let b = false;
        let z = false;
        const KYCInfoList = response.body.get_kycinfo_list;
        if (KYCInfoList){
          for (let i = 0; i < KYCInfoList.length; i++) {
            const name = KYCInfoList[i].real_name;
            const bankAccount = KYCInfoList[i].bank_account
            if (name != this.verified.real_name){
              b = true;
              break;
            }
            if (bankAccount == this.verified.bank_account && !this.isEdit){
              z = true;
              break;
            }
            if (this.isEdit && KYCInfoList[i].id != this.verified.id && bankAccount == this.verified.bank_account){
              z = true;
              break;
            }
          }
        }
        if (b){
          Notify({type: "warning",message:"同一账户下的所有银行卡持卡人必须为同一人"});
          this.canSubmit = true;
          return false;
        }
        if (z){
          Notify({type: "warning",message:"不能重复绑定相同卡号的银行卡"});
          this.canSubmit = true;
          return false;
        }
        let isChange = false;
        if (this.isEdit){
          if (this.verified.real_name !== this.userName || this.verified.bank_account !== this.bankCard || this.verified.card_number !== this.idCard || this.verified.card_type !== this.cardType || oldBankType !== this.verified.bank_type){
            isChange = true;
          }
        }
        if (!this.isEdit || (this.isEdit && isChange)){
          const data = {"user_name":this.verified.real_name,"bank_card":this.verified.bank_account,"id_card":this.verified.card_number,"card_type": this.verified.card_type};
          // if (data.card_type == 3){
          //   data.id_card = 'H' + data.id_card;
          // }
          // if (data.card_type == 12){
          //   data.id_card = 'M' + data.id_card;
          // }
          if (this.verified.bank_type == 0){
            verificationBankCard(data).then(response => {
              const platformCode = response.body.platform_code;
              const errtext = response.body.platform_desc;
              if (platformCode != '001000000'){
                Notify({type: "warning",message:errtext});
                this.canSubmit = true;
                return false;
              }
              if(this.isEdit){
                this.verified.id = this.id;
                modifyKYCInfo(this.verified).then(response => {
                  this.toVerified();
                });
              }else{
                addKYCInfo(this.verified).then(response => {
                  this.toVerified();
                });
              }
            })
          }else {
            if(this.isEdit){
              this.verified.id = this.id;
              modifyKYCInfo(this.verified).then(response => {
                this.toVerified();
              });
            }else{
              addKYCInfo(this.verified).then(response => {
                this.toVerified();
              });
            }
          }
        }else {
          if(this.isEdit){
            this.verified.id = this.id;
            modifyKYCInfo(this.verified).then(response => {
              this.toVerified();
            });
          }else{
            addKYCInfo(this.verified).then(response => {
              this.toVerified();
            });
          }
        }
      });

    },
    initVerified(){
      this.type = this.$route.params.type;
      this.id = this.$route.query.id;
      if(this.id && this.id != null){
        this.isEdit = true;
        getKYCInfo({id:this.id}).then(response => {
          this.verified = response.body;
          this.userName = this.verified.real_name;
          this.bankCard = this.verified.bank_account;
          this.idCard = this.verified.card_number;
          this.cardType = this.verified.card_type;
          if (this.verified.bank_card_type == 'D'){
            this.verified.bank_card_type_name = '借记卡';
          }else if(this.verified.bank_card_type == 'C'){
            this.verified.bank_card_type_name = '信用卡';
          } else {
            this.verified.bank_card_type_name = null;
          }
          this.bankType = this.columns6[this.verified.bank_type];

          if (this.verified.identity_pic_positive){
            this.identityPicPositivePicFileList[0] = {url: this.picUrl + this.verified.identity_pic_positive}
          }
          if (this.verified.identity_pic_negative){
            this.identityPicNegativePicFileList[0] = {url: this.picUrl + this.verified.identity_pic_negative}
          }
          this.initMemberProfile();

        });

      }else {
        this.isEdit = false;
        this.verified = {
          real_name:null,
          card_number:null,
          default_selected:0,
          identity_pic_positive: null,
          identity_pic_negative: null,
          bank_type: 0,
          bank_account:null,
          card_type: 0,
          bank_name: null,
          bank_code: null,
          bin_info_id: null,
          bank_info_id: null,
          bank_card_type: null,
        },
          this.userName = this.verified.real_name;
        this.bankCard = this.verified.bank_account;
        this.idCard = this.verified.card_number;
        this.cardType = this.verified.card_type;
        if (this.verified.bank_card_type == 'D'){
          this.verified.bank_card_type_name = '借记卡';
        }else if(this.verified.bank_card_type == 'C'){
          this.verified.bank_card_type_name = '信用卡';
        } else {
          this.verified.bank_card_type_name = null;
        }
        this.bankType = this.columns6[this.verified.bank_type];

        if (this.verified.identity_pic_positive){
          this.identityPicPositivePicFileList[0] = {url: this.picUrl + this.verified.identity_pic_positive}
        }
        if (this.verified.identity_pic_negative){
          this.identityPicNegativePicFileList[0] = {url: this.picUrl + this.verified.identity_pic_negative}
        }
        this.initMemberProfile();
      }

    },
    toVerified(){
      if(this.type === 1){
        this.$router.push('verifiedPay');
      }else if(this.type === 2){
        this.$router.push({name:'verifiedUmf',params:{payType:this.$route.params.payType}});
      }else if(this.getPlatFormType() !== "CN" && (this.type === 3 || this.type === 5)){
        this.$router.push({path:"/UPOPPay",query:{id:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else if(this.getPlatFormType() === "CN" && (this.type === 4 || this.type === 6)){
        this.$router.push({path:"/UMFPay",query:{id:this.$route.params.orderId,warehouseType:this.$route.params.warehouseType}})
      }else{
        this.$router.push('verified');
      }
    },
    getFileMaxSize(value){
      getSysConfig({key:value}).then( response => {
        this.fileMaxSize = parseInt(response.body.value) * 1024 * 1000;
      })
    },
    showBankClick(){
      if(this.verified.bank_card_type === "D"){
        this.showBankColumns = this.showBankColumnsDebit;
        this.showBank = true;
      }else if(this.verified.bank_card_type === "C"){
        this.showBankColumns = this.showBankColumnsCredit;
        this.showBank = true;
      }else{
        Notify({type: "warning",message:"请先选择银行卡类型"});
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
.changeColor{
  color: red !important;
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
  margin: 15px;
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
  /deep/ .van-button{
    background: @red-color4;
    color:#fff
  }
}
.verified-container {
  border-radius: 8px;
  overflow: hidden;
}
.verified-list{
  margin-bottom: 10px;
  border-radius: 8px;
  overflow: hidden;
}
.upload-container{
  background: #fff;
  padding: 10px 16px;
}
.upload-container-list{
  text-align: center;
}

@media screen and (max-width: 320px) {
  .cart-btn {
    width: 25%;
  }
}

</style>
