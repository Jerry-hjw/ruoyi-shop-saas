<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main bankLists">
        <h1 class="h1">已保存银行卡</h1>
        <div style="margin: 7px 0 7px">
          <span style="color: #f5575e;">*如实名认证信息错误，请解绑所有银行卡后再更改实名认证信息。如绑定银行卡超出限额，请增加绑定同名银行卡。</span>
        </div>
        <el-button class="addButton" type="primary" @click="add">新增银行卡</el-button>
        <div v-if="KYCInfoList && KYCInfoList.get_kycinfo_list.length>0" class="bankLists_ul">
          <li v-for="obj,index in KYCInfoList.get_kycinfo_list" :key="index" :class="{'active': obj.default_selected === 1}">
            <p class="p1">{{ obj.bank_name }}</p>
            <p class="p2">
              {{ obj.real_name }} <br>
              {{ certificateCardNumber(obj.bank_account) }}
            </p>
            <p class="p3">
              <span class="span1" @click="setDefault(obj)">设为默认</span>
              <span class="span1" @click="toVerifiedEdit(obj)">修改</span>
              <span class="span1" @click="deleteAdress(obj)">解绑</span>
            </p>
            <i class="icon" />
          </li>
        </div>
        <el-empty v-else-if="!isEditContainer" :image-size="150" description="暂无银行卡" />
        <h1 v-if="isEditContainer" class="h2">
          <span v-if="isEdit">修改银行卡</span>
          <span v-else>新增银行卡</span>
        </h1>
        <span v-if="isEditContainer" style="color: #f5575e">*为了您的资金安全，您绑定的银行卡必须与您的实名信息一致。</span>
        <div v-if="isEditContainer" class="bankLists_form">
          <el-form ref="form" :model="verified" label-width="120px" :show-message="false">

            <el-form-item label="银行类型" :required="true">
              <el-select v-model="bankType" placeholder="请选择" @change="onConfirm6">
                <el-option
                  v-for="item in columns6"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
            <template v-if="getShopType() === 'CN'">
              <el-form-item label="银行卡类型" :required="true">
                <el-select v-model="bank_card_type_name" placeholder="请选择" value-key="name" @change="onBankTypeConfirm">
                  <el-option
                    v-for="item in showBankTypeColumns"
                    :key="item.code"
                    :label="item.name"
                    :value="item"
                  />
                </el-select>
              </el-form-item>

              <el-form-item label="银行名称" :required="true">
                <el-input v-if="bankType === '境外发卡行'" v-model="verified.bank_name" />
                <el-select v-if="bankType === '中国境内发卡行'" v-model="verified.bank_name" placeholder="请选择" value-key="name" @change="onBankConfirm">
                  <el-option
                    v-for="item in showBankColumns"
                    :key="item.name"
                    :label="item.name"
                    :value="item"
                  />
                </el-select>
              </el-form-item>
            </template>
            <el-form-item label="银行卡号" :required="true" >
              <el-input v-model="verified.bank_account" @change="verificationBank" placeholder="请输入银行卡号" />
            </el-form-item>
            <el-form-item label="持卡人姓名" :required="true">
              <el-input v-model="verified.real_name" disabled />
            </el-form-item>
            <el-form-item label="证件类型" :required="true">
              <el-input v-model="certificatesType" disabled />
            </el-form-item>
            <el-form-item label="证件号码" :required="true">
              <el-input v-model="verified.card_number" disabled />
            </el-form-item>
            <el-form-item>
              <div>
                <span v-if="bankType === '境外发卡行'" style="color: #969799">境外发卡行请先输入银行卡号。</span>
              </div>
              <div>
                <span style="color: #969799;margin-top: 10px">如果您的银行卡验证不成功，请确认您的身份证件信息是否准确。如需修改请前往</span>
                <span style="color: red; text-decoration: underline;" @click="go('/user/verified')">实名认证</span>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="onSubmit">保存</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {getCurrency,getShopType} from "@/api/api";
import UserMenu from '@/components/userMenu'
import { mapActions } from 'vuex'
import { deleteKYCInfo, getKYCInfoList, modifyKYCInfoDefaultSetting, getBankInfo, modifyKYCInfo, addKYCInfo, verificationBankCard, getKYCInfo, getBankCardBin } from '@/api/shop/verified'
import { getMemberProfile } from '@/api/shop/personal'

export default {
  name: 'UserBankLists',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      isEditContainer: false,
      isEdit: false,
      KYCInfoList: {
        get_kycinfo_list: []
      },
      userName: null,
      bankCard: null,
      idCard: null,
      cardType: 0,
      bankType: '中国境内发卡行',
      showBankColumns: [],
      showBankColumnsDebit: [],
      showBankColumnsCredit: [],
      certificatesType: '身份证',
      canSubmit: true,
      verified: {
        real_name: null,
        card_number: null,
        default_selected: 0,
        identity_pic_positive: null,
        identity_pic_negative: null,
        bank_type: 0,
        bank_account: null,
        card_type: 0,
        bank_name: null,
        bank_code: null,
        bin_info_id: null,
        bank_info_id: null,
        bank_card_type: null
      },
      bank_card_type_name: null,
      columns5: [{ name: '身份证', code: 0 }, { name: '护照', code: 1 }, { name: '港澳台居民身份证', code: 2 }, { name: '港澳居民往来大陆通行证', code: 3 }, { name: '台湾居民往来大陆通行证', code: 4 }, { name: '外国人永久居留身份证', code: 5 }, { name: '港澳居民居住证', code: 6 }, { name: '台湾居民居住证', code: 7 }, { name: '内地居民港澳通行证', code: 8 }],
      columns6: ['中国境内发卡行', '境外发卡行'],
      columns7: [{ name: '身份证', code: 0 }, { name: '护照', code: 1 }, { name: '港澳居民往来大陆通行证', code: 3 }, { name: '台湾居民往来大陆通行证', code: 4 }, { name: '内地居民港澳通行证', code: 8 }, { name: '军官证', code: 9 }, { name: '警官证', code: 10 }, { name: '士兵证', code: 11 }],
      columnsAll: [{ name: '身份证', code: 0 }, { name: '护照', code: 1 }, { name: '港澳台居民身份证', code: 2 }, { name: '港澳居民往来大陆通行证（香港）', code: 3 }, { name: '台湾居民往来大陆通行证', code: 4 }, { name: '外国人永久居留身份证', code: 5 }, { name: '港澳居民居住证', code: 6 }, { name: '台湾居民居住证', code: 7 }, { name: '内地居民港澳通行证', code: 8 }, { name: '军官证', code: 9 }, { name: '警官证', code: 10 }, { name: '士兵证', code: 11 }, { name: '港澳居民来往大陆通行证（澳门）', code: 12 }],
      showBankTypeColumns: [{ name: '信用卡', code: 'C' }, { name: '借记卡', code: 'D' }]
    }
  },
  computed: {
  },
  async mounted() {
    await this.initKYCInfoList()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    getShopType(){
      return getShopType();
    },
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    async add() {
      await this.initBankInfo()
      this.isEdit = false
      this.isEditContainer = true
    },
    async initKYCInfoList() {
      this.canSubmit = true
      this.verified = {
        real_name: null,
        card_number: null,
        default_selected: 0,
        identity_pic_positive: null,
        identity_pic_negative: null,
        bank_type: 0,
        bank_account: null,
        card_type: 0,
        bank_name: null,
        bank_code: null,
        bin_info_id: null,
        bank_info_id: null,
        bank_card_type: null
      }
      this.bank_card_type_name = null
      this.loadingOpen()
      const response = await getKYCInfoList()
      this.loadingStop()
      this.KYCInfoList = response.body
      // if (this.KYCInfoList.get_kycinfo_list.length <= 0) {
      // }
    },
    deleteAdress(obj) {
      const that = this
      const params = { id: obj.id }
      this.$confirm('确认删除吗？')
        .then(async _ => {
          that.loadingOpen()
          const response = await deleteKYCInfo(params)
          that.loadingStop()
          if (response.head.code === '00') {
            that.initKYCInfoList()
          }
        })
    },
    certificateCardNumber(str) {
      if (str && str != null) {
        return str.replace(/^(.{7})(?:\w+)(.{4})$/, '\$1****\$2')
      }
    },
    async toVerifiedEdit(obj) {
      await this.initBankInfo(obj)
      this.isEdit = true
      this.isEditContainer = true
    },
    async setDefault(obj) {
      const params = { id: obj.id, default_selected: 1 }
      this.loadingOpen()
      const response = await modifyKYCInfoDefaultSetting(params)
      this.loadingStop()
      if (response.head.code === '00') {
        await this.initKYCInfoList()
      }
    },
    onConfirm6(v) {
      this.verified.bank_name = null
    },
    onBankTypeConfirm(value) {
      this.verified.bank_card_type = value.code
      this.verified.bank_card_type_name = value.name
      if (this.bankType === '中国境内发卡行') {
        if (this.verified.bank_card_type !== value.code) {
          this.verified.bank_name = null
          this.verified.bank_info_id = null
          this.verified.bank_code = null
        }
        if (this.verified.bank_card_type === 'D') {
          this.showBankColumns = this.showBankColumnsDebit
        } else if (this.verified.bank_card_type === 'C') {
          this.showBankColumns = this.showBankColumnsCredit
        }
      }
    },
    async initBankInfo(obj) {
      this.loadingOpen()
      const response = await getBankInfo()
      this.loadingStop()
      this.showBankColumnsDebit = response.body.bank_info_models_debit
      this.showBankColumnsCredit = response.body.bank_info_models_credit
      if (this.verified.bank_card_type === 'D') {
        this.showBankColumns = this.showBankColumnsDebit
      } else if (this.verified.bank_card_type === 'C') {
        this.showBankColumns = this.showBankColumnsCredit
      }

      if (this.verified.bank_type === 0) {
        for (let i = 0; i < this.columnsAll.length; i++) {
          if (this.columnsAll[i].code === this.verified.card_type) {
            this.certificatesType = this.columnsAll[i].name
            break
          }
        }
      } else {
        for (let i = 0; i < this.columnsAll.length; i++) {
          if (this.columnsAll[i].code === this.verified.card_type) {
            this.certificatesType = this.columnsAll[i].name
            break
          }
        }
      }
      // info
      if (obj) {
        this.loadingOpen()
        const responseKYCInfo = await getKYCInfo({ id: obj.id })
        this.loadingStop()
        this.verified = responseKYCInfo.body
        this.userName = this.verified.real_name
        this.bankCard = this.verified.bank_account
        this.idCard = this.verified.card_number
        this.cardType = this.verified.card_type
        if (this.verified.bank_card_type === 'D') {
          this.verified.bank_card_type_name = '借记卡'
          this.bank_card_type_name = this.showBankTypeColumns[1]
        } else if (this.verified.bank_card_type === 'C') {
          this.verified.bank_card_type_name = '信用卡'
          this.bank_card_type_name = this.showBankTypeColumns[0]
        } else {
          this.verified.bank_card_type_name = null
        }
        this.bankType = this.columns6[this.verified.bank_type]

      // if (this.verified.identity_pic_positive) {
      //   this.identityPicPositivePicFileList[0] = { url: this.picUrl + this.verified.identity_pic_positive }
      // }
      // if (this.verified.identity_pic_negative) {
      //   this.identityPicNegativePicFileList[0] = { url: this.picUrl + this.verified.identity_pic_negative }
      // }
      } else {
        this.isEdit = false
        this.verified = {
          real_name: null,
          card_number: null,
          default_selected: 0,
          identity_pic_positive: null,
          identity_pic_negative: null,
          bank_type: 0,
          bank_account: null,
          card_type: 0,
          bank_name: null,
          bank_code: null,
          bin_info_id: null,
          bank_info_id: null,
          bank_card_type: null
        }
        this.userName = this.verified.real_name
        this.bankCard = this.verified.bank_account
        this.idCard = this.verified.card_number
        this.cardType = this.verified.card_type
        if (this.verified.bank_card_type === 'D') {
          this.verified.bank_card_type_name = '借记卡'
          this.bank_card_type_name = this.showBankTypeColumns[1]
        } else if (this.verified.bank_card_type === 'C') {
          this.verified.bank_card_type_name = '信用卡'
          this.bank_card_type_name = this.showBankTypeColumns[0]
        } else {
          this.verified.bank_card_type_name = null
        }
        this.bankType = this.columns6[this.verified.bank_type]

        if (this.verified.identity_pic_positive) {
          this.identityPicPositivePicFileList[0] = { url: this.picUrl + this.verified.identity_pic_positive }
        }
        if (this.verified.identity_pic_negative) {
          this.identityPicNegativePicFileList[0] = { url: this.picUrl + this.verified.identity_pic_negative }
        }
      }
      this.initMemberProfile()
    },
    async initMemberProfile() {
      const that = this
      this.loadingOpen()
      const response = await getMemberProfile()
      this.loadingStop()
      const profile = response.body
      const realName = profile.real_name
      const cardNumber = profile.card_number
      const cardType = profile.card_type
      if (!realName || !cardNumber || !(cardType + '')) {
        this.$confirm('您还未完善实名认证，请完善')
          .then(async _ => {
            that.$router.push('/user/verified')
          })
      }
      that.memberProfile = response.body
      that.memberProfile.head_icon = response.body.head_icon
      this.verified.real_name = that.memberProfile.real_name
      this.verified.card_number = that.memberProfile.card_number
      this.verified.card_type = that.memberProfile.card_type
      if (this.verified.bank_type === 0) {
        for (let i = 0; i < this.columnsAll.length; i++) {
          if (this.columnsAll[i].code === this.verified.card_type) {
            this.certificatesType = this.columnsAll[i].name
            break
          }
        }
      } else {
        for (let i = 0; i < this.columnsAll.length; i++) {
          if (this.columnsAll[i].code === this.verified.card_type) {
            this.certificatesType = this.columnsAll[i].name
            break
          }
        }
      }
    },
    onBankConfirm(value) {
      this.verified.bank_name = value.name
      this.verified.bank_info_id = value.id
      this.verified.bank_code = value.code
    },
    async onSubmit() {
      // if (!this.identityPicPositivePicFileList[0]){
      //   Notify({type: 'warning', message: "上传人像面不能为空"});
      //   return false;
      // }
      // if (!this.identityPicNegativePicFileList[0]){
      //   Notify({type: 'warning', message: "上传国微面不能为空"});
      //   return false;
      // }
      if (!this.canSubmit) {
        return false
      }
      this.canSubmit = false
      var oldBankType = this.verified.bank_type
      for (let i = 0; i < this.columns6.length; i++) {
        if (this.bankType === this.columns6[i]) {
          this.verified.bank_type = i
          break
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
      if(this.getShopType() === "CN"){
        if (!this.verified.bank_name) {
          this.$notify({
            message: '银行名称不能为空',
            type: 'warning'
          })
          this.canSubmit = true
          return false
        }
        if (!this.verified.bank_card_type) {
          this.$notify({
            message: '银行卡类型不能为空',
            type: 'warning'
          })
          this.canSubmit = true
          return false
        }
      }
      if (!this.verified.bank_account) {
        this.$notify({
          message: '银行卡号不能为空',
          type: 'warning'
        })
        this.canSubmit = true
        return false
      }
      const numberReg = /^[0-9]*$/
      if (!numberReg.test(this.verified.bank_account)) {
        this.$notify({
          message: '银行卡号必须为数字',
          type: 'warning'
        })
        this.canSubmit = true
        return false
      }

      if (!this.verified.real_name) {
        this.$notify({
          message: '持卡人不能为空',
          type: 'warning'
        })
        this.canSubmit = true
        return false
      }
      // const idCardReg = /^[1-9]\d{5}(18|19|([23]\d))\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$)|(^[1-9]\d{5}\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{2}$
      // if (this.verified.card_type !== undefined){
      //   Notify({type: "warning",message:"证件类型不能为空"});
      //   return false;
      // }
      if (!this.verified.card_number) {
        this.$notify({
          message: '证件号码不能为空',
          type: 'warning'
        })
        this.canSubmit = true
        return false
      }
      // if (!numberReg.test(this.verified.card_number)){
      //   Notify({type: "warning",message:"证件号码必须为数字"});
      //   return false;
      // }
      if (this.verified.bank_type === 0) {
        this.verified.bin_info_id = null
      }
      if (this.verified.bank_type === 1) {
        this.verified.bank_info_id = null
      }
      this.loadingOpen()
      const response = await getKYCInfoList()
      this.loadingStop()
      let b = false
      let z = false
      const KYCInfoList = response.body.get_kycinfo_list
      if (KYCInfoList) {
        for (let i = 0; i < KYCInfoList.length; i++) {
          const name = KYCInfoList[i].real_name
          const bankAccount = KYCInfoList[i].bank_account
          if (name !== this.verified.real_name) {
            b = true
            break
          }
          if (bankAccount === this.verified.bank_account && !this.isEdit) {
            z = true
            break
          }
          if (this.isEdit && KYCInfoList[i].id !== this.verified.id && bankAccount === this.verified.bank_account) {
            z = true
            break
          }
        }
      }
      if (b) {
        this.$notify({
          message: '同一账户下的所有银行卡持卡人必须为同一人',
          type: 'warning'
        })
        this.canSubmit = true
        return false
      }
      if (z) {
        this.$notify({
          message: '不能重复绑定相同卡号的银行卡',
          type: 'warning'
        })
        this.canSubmit = true
        return false
      }
      let isChange = false
      if (this.isEdit) {
        if (this.verified.real_name !== this.userName || this.verified.bank_account !== this.bankCard || this.verified.card_number !== this.idCard || this.verified.card_type !== this.cardType || oldBankType !== this.verified.bank_type) {
          isChange = true
        }
      }
      this.loadingOpen()
      if (!this.isEdit || (this.isEdit && isChange)) {
        const data = { 'user_name': this.verified.real_name, 'bank_card': this.verified.bank_account, 'id_card': this.verified.card_number, 'card_type': this.verified.card_type }
        // if (data.card_type == 3){
        //   data.id_card = 'H' + data.id_card;
        // }
        // if (data.card_type == 12){
        //   data.id_card = 'M' + data.id_card;
        // }
        if (this.verified.bank_type === 0) {
          const response = await verificationBankCard(data)
          const platformCode = response.body.platform_code
          const errtext = response.body.platform_desc
          if (platformCode !== '001000000') {
            this.$notify({
              message: errtext,
              type: 'warning'
            })
            this.canSubmit = true
            this.loadingStop()
            return false
          }
          if (this.isEdit) {
            // this.verified.id = this.id
            await modifyKYCInfo(this.verified)
            await this.initKYCInfoList()
            this.isEditContainer = false
          } else {
            await addKYCInfo(this.verified)
            await this.initKYCInfoList()
            this.isEditContainer = false
          }
        } else {
          if (this.isEdit) {
            // this.verified.id = this.id
            await modifyKYCInfo(this.verified)
            await this.initKYCInfoList()
            this.isEditContainer = false
          } else {
            await addKYCInfo(this.verified)
            await this.initKYCInfoList()
            this.isEditContainer = false
          }
        }
      } else {
        if (this.isEdit) {
          // this.verified.id = this.id
          await modifyKYCInfo(this.verified)
          await this.initKYCInfoList()
          this.isEditContainer = false
        } else {
          await addKYCInfo(this.verified)
          await this.initKYCInfoList()
          this.isEditContainer = false
        }
      }
      this.loadingStop()
    },
    async verificationBank() {
      if (this.bankType === '境外发卡行') {
        this.loadingOpen()
        const response = await getBankCardBin(this.verified.bank_account)
        this.loadingStop()
        const cardBin = response.body.upop_card_bin_info_model
        if (cardBin.id) {
          const issuingRegion = cardBin.issuing_region
          if (issuingRegion === '0156') {
            this.$notify({
              message: '您的卡是中国境内卡，请选择中国境内发卡行',
              type: 'warning'
            })
            return
          }
          this.verified.bank_name = cardBin.issuer_name
          this.verified.bank_card_type = cardBin.card_type
          if (this.verified.bank_card_type === 'D') {
            this.verified.bank_card_type_name = '借记卡'
            this.bank_card_type_name = this.showBankTypeColumns[1]
          }
          if (this.verified.bank_card_type === 'C') {
            this.verified.bank_card_type_name = '信用卡'
            this.bank_card_type_name = this.showBankTypeColumns[0]
          }
          this.verified.bin_info_id = cardBin.id
          this.verified.bank_code = cardBin.bank_code
        } else {
          // this.verified.bank_name = null;
          // this.verified.bank_card_type = null;
          // this.verified.bank_card_type_name = null;
          // this.verified.bank_code = null;
        }
      }
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.user{
  background: #fff;
  padding: 40px 0;
  .layout{
    display: flex;
  }

  .user_left{
    width: 200px;
  }
  .user_main{
    flex:1;
    margin-left: 20px;
    .h1{
      height: 40px;
      border-bottom: 1px solid #ddd;
      font-size: 18px;
      color: #000;
      text-indent: 10px;
    }
  }
}
.bankLists{
  .bankLists_ul{
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    grid-row-gap: 10px;
    grid-column-gap: 10px;
    margin-bottom: 100px;
    li{
      border: 1px solid #ddd;
      border-top-width:7px;
      position: relative;
      // border-color: $redColor;
      .p1{
        border-bottom: 1px solid #ddd;
        font-size:14px ;
        color: #000;
        padding: 10px 15px;
        font-weight: bold;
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
  .h2{
    font-size: 18px;
    color: #000;
    margin-bottom: 20px;
  }
  .bankLists_form::v-deep{
    padding-top: 20px;
    width: 100%;
    max-width: 500px;
    .img_update{
      display: flex;
      margin-top: 10px;
      .avatar-uploader{
        margin-right: 20px;
      }
      .avatar-uploader .el-upload {
        cursor: pointer;
        position: relative;
        overflow: hidden;
      }
      .avatar-uploader .el-upload:hover {
        border-color: #409EFF;
      }
      .avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 100px;
        height: 100px;
        line-height: 100px;
        text-align: center;

      }
      .icon{
        display: inline-block;
        width: 150px;
        height: 100px;
        background-size: 100% 100%;
      }
      .icon_back{
        background-image: url(~@/assets/icons/IDcard-back.png);
      }
      .icon_front{
        background-image: url(~@/assets/icons/IDcard-front.png);
      }
      .p{
        display: block;
        margin-top: -20px;
      }
      .avatar {
        width: 150px;
        height: 100px;
        display: block;
      }
    }

    .el-form-item__label{
      font-weight: normal;
      padding-right: 20px;
    }
    .el-form-item{
      margin-bottom: 5px;
    }
    .el-button{
      margin-top: 15px;
      padding: 15px 45px;
    }
    .el-form-item__error{
      position: initial;
    }
  }
  .addButton{
    margin: 10px 0 30px;
  }

}
</style>
