<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main userDistributor">
        <h1 class="h1">分销商申请</h1>
        <div class="userDistributor_form">
          <el-form ref="form" :model="distributor" label-width="130px" :show-message="false">
            <el-form-item label="分销商类型" :required="true">
              <el-select v-model="type" placeholder="请选择" @change="changeType">
                <el-option
                  label="个人"
                  value="个人"
                >
                  个人
                </el-option>
                <el-option
                  label="企业/组织"
                  value="企业/组织"
                >
                  企业/组织
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item :label="name" :required="true">
              <el-input v-model="distributor.name" />
            </el-form-item>
            <el-form-item :label="certificatesTypeName" :required="true">
              <el-select v-if="type === '个人'" v-model="certificatesType" placeholder="请选择">
                <el-option
                  v-for="item in columns5"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
              <el-select v-else v-model="certificatesType" placeholder="请选择">
                <el-option
                  v-for="item in columns4"
                  :key="item"
                  :label="item"
                  :value="item"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="证件号码" :required="true">
              <el-input v-model="distributor.certificates_no" placeholder="请输入证件号码"/>
            </el-form-item>
            <el-form-item v-if="type === '个人'" label="上传证件照片" :required="true">
              <div class="img_update">
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  :show-file-list="false"
                  :http-request="afterReadIdentityPicPositivePic"
                  :file-list="identityPicPositivePicFileList"
                >
                  <img v-if="distributor.identity_pic_positive" :src="distributor.identity_pic_positive | getImg" class="avatar">
                  <i v-else class="icon icon_back" />
                  <p class="p">上传证件正面</p>
                </el-upload>
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  :show-file-list="false"
                  :http-request="afterReadIdentityPicNegativePic"
                  :file-list="identityPicNegativePicFileList"
                >
                  <img v-if="distributor.identity_pic_negative" :src="distributor.identity_pic_negative | getImg" class="avatar">
                  <i v-else class="icon icon_front" />
                  <p class="p">上传证件反面</p>
                </el-upload>
              </div>
            </el-form-item>
            <el-form-item v-else label="上传证件照片" :required="true">
              <div class="img_update">
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  :show-file-list="false"
                  :http-request="afterReadCertificatesPic"
                  :file-list="certificatesPicFileList"
                >
                  <img v-if="distributor.certificates_pic" :src="distributor.certificates_pic |getImg" class="avatar">
                  <i v-else class="icon icon_back" />
                  <p class="p">上传证件</p>
                </el-upload>
              </div>
            </el-form-item>
            <el-form-item v-if="type !== '个人'" label="联系人" :required="true">
              <el-input v-model="distributor.contacts_person" placeholder="请输入联系人"/>
            </el-form-item>
            <el-form-item label="联系电话" :required="true">
              <el-input v-model="distributor.contacts_phone" placeholder="请输入联系电话"/>
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="distributor.email" placeholder="请输入邮箱"/>
            </el-form-item>
            <h1 class="h2">提现账号</h1>
            <p class="p1">必须与申请分销商的姓名相同</p>
            <el-form-item label="所属银行" :required="true">
              <el-input v-model="distributor.bank_name" placeholder="请输入所属银行"/>
            </el-form-item>
            <el-form-item label="卡号" :required="true">
              <el-input v-model="distributor.account_no" placeholder="请输入卡号"/>
            </el-form-item>
            <el-form-item label="持卡人姓名" :required="true">
              <el-input v-model="distributor.account_name" placeholder="请输入持卡人姓名"/>
            </el-form-item>
            <el-form-item>
              <p class="p"><el-checkbox v-model="isApproveProtocol">同意阅读并接受</el-checkbox><b @click="goProtocol('distributor.rules.content')">《分销商条款》</b></p>
              <el-button type="primary" @click="onSubmit">申请</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserMenu from '@/components/userMenu'
import { mapActions } from 'vuex'
import { getImgUrl, getApiServerUrl } from '@/api/api'
import { uploadPic, saveDistributor, getDistributor } from '@/api/shop/distributor'
import { getSysConfig } from '@/api/shop/common'
import Compressor from 'compressorjs'

export default {
  name: 'UserDistributor',
  components: {
    UserMenu
  },
  props: [],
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
        account_name: null,
      },
      baseUrl: undefined,
      picUrl: undefined,
      setIconAction: undefined,
      isEdit: false,
      id: null,
      type: '个人',
      companyType: '企业/组织',
      certificatesType: '中国居民身份证',
      certificatesTypeName: '证件类型',
      verified: {
        real_name: null,
        card_number: null,
        default_selected: 0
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
      columns5: ['中国居民身份证', '护照', '港澳台居民身份证', '港澳居民往来大陆通行证',
        '台湾居民往来大陆通行证', '外国人永久居留身份证', '港澳居民居住证', '台湾居民居住证'],
      rules: [{

      }],
      fileMaxSize: 500 * 1024,
      fileNameMaxLength: 100,
      name: '姓名' // 单位名称
    }
  },
  computed: {
  },
  async mounted() {
    await this.initData()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    async initData() {
      this.baseUrl = getApiServerUrl()
      this.picUrl = getImgUrl()
      this.setIconAction = this.baseUrl + '/distributor/savePic'
      this.getFileMaxSize('file.max.size')
      this.getFileNameMaxLength('file.name.max.length')
      const response = await getDistributor()
      if (response.body.id) {
        const body = response.body
        this.distributor.id = body.id
        this.distributor.distributor_type = body.distributor_type
        this.distributor.name = body.name
        this.distributor.company_type = body.company_type
        this.distributor.certificates_no = body.certificates_no
        this.distributor.certificates_pic = body.certificates_pic
        this.distributor.contacts_person = body.contacts_person
        this.distributor.contacts_phone = body.contacts_phone
        this.distributor.email = body.email
        this.distributor.identity_pic_positive = body.identity_pic_positive
        this.distributor.identity_pic_negative = body.identity_pic_negative
        this.distributor.certificates_type = body.certificates_type
        this.distributor.audit_status = body.audit_status
        if (this.distributor.distributor_type === 0) {
          this.type = this.column[1]
        } else {
          this.type = this.column[0]
        }
        if (this.distributor.company_type === 0) {
          this.companyType = this.columns4[0]
        } else {
          this.companyType = this.columns4[1]
        }
        this.certificatesPicFileList[0] = { url: this.picUrl + this.distributor.certificates_pic }
        this.identityPicPositivePicFileList[0] = { url: this.picUrl + this.distributor.identity_pic_positive }
        this.identityPicNegativePicFileList[0] = { url: this.picUrl + this.distributor.identity_pic_negative }
      }
    },
    reset() {
      // 清空原有数据
      this.distributor.distributor_type = null
      this.distributor.name = null
      this.distributor.company_type = null
      this.distributor.certificates_no = null
      this.distributor.certificates_pic = null
      this.distributor.contacts_person = null
      this.distributor.contacts_phone = null
      this.distributor.email = null
      this.distributor.identity_pic_positive = null
      this.distributor.identity_pic_negative = null
      this.type = '个人'
      this.companyType = '企业/组织'
      this.certificatesTypeName = '证件类型'
      this.distributor.bank_name = null
      this.distributor.account_no = null
      this.distributor.account_name = null
      this.certificatesPicFileList = []
      this.identityPicPositivePicFileList = []
      this.identityPicNegativePicFileList = []
      this.isApproveProtocol = false
    },
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    changeType() {
      if (this.type === '个人') {
        this.name = '姓名'
        this.certificatesType = '中国居民身份证'
        this.certificatesTypeName = '证件类型'
      } else {
        this.name = '单位名称'
        this.certificatesType = '企业/组织'
        this.certificatesTypeName = '单位性质'
      }
    },
    async getFileMaxSize(value) {
      const response = await getSysConfig({ key: value })
      this.fileMaxSize = parseInt(response.body.value) * 1024 * 1000
    },
    async getFileNameMaxLength(value) {
      const response = await getSysConfig({ key: value })
      this.fileNameMaxLength = parseInt(response.body.value)
    },
    afterReadCertificatesPic(res) {
      const url = this.setIconAction
      const that = this
      that.certificatesPicSave = false
      new Compressor(res.file, {
        quality: 0.4, async success(file) {
          const formData = new FormData()
          formData.append('file', file, file.name)
          const response = await uploadPic(url, formData)
          if (!response.body.success) {
            that.$notify({
              message: '上传图片失败',
              type: 'warning'
            });
            return
          }
          that.distributor.certificates_pic = response.body.pic_url
          that.certificatesPicSave = true
        }
      })
    },
    afterReadIdentityPicPositivePic(res) {
      const url = this.setIconAction
      const that = this
      that.identityPicPositivePicSave = false
      new Compressor(res.file, {
        quality: 0.4, async success(file) {
          const formData = new FormData()
          formData.append('file', file, file.name)
          const response = await uploadPic(url, formData)
          if (!response.body.success) {
            that.$notify({
              message: '上传图片失败',
              type: 'warning'
            });
            return
          }
          that.distributor.identity_pic_positive = response.body.pic_url
          that.identityPicPositivePicSave = true
        }
      })
    },
    afterReadIdentityPicNegativePic(res) {
      const url = this.setIconAction
      const that = this
      that.identityPicNegativePicSave = false
      new Compressor(res.file, {
        quality: 0.4, async success(file) {
          const formData = new FormData()
          formData.append('file', file, file.name)
          const response = await uploadPic(url, formData)
          if (!response.body.success) {
            that.$notify({
              message: '上传图片失败',
              type: 'warning'
            });
            return
          }
          that.distributor.identity_pic_negative = response.body.pic_url
          that.identityPicNegativePicSave = true
        }
      })
    },
    async onSubmit() {
      this.isSubmit = true

      if ((this.type === '企业/组织' && !this.certificatesPicSave) || (this.type === '个人' && !this.identityPicPositivePicSave && !this.readIdentityPicNegativePicSave)) {
        this.$notify({
          message: '图片正在上传中..',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }

      if (this.type === this.columns[0] && (this.distributor.name == null || this.distributor.name.trim() === '')) {
        this.$notify({
          message: '姓名不能为空',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }
      if (this.type === this.columns[1] && (this.distributor.name == null || this.distributor.name.trim() === '')) {
        this.$notify({
          message: '单位名称不能为空',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }
      if (this.type === this.columns[0]) {
        if (this.distributor.certificates_no == null || this.distributor.certificates_no.trim() === '') {
          this.$notify({
          message: '证件号码不能为空',
          type: 'warning'
        });
          this.isSubmit = false
          return false
        }
        const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/
        if (!reg.test(this.distributor.certificates_no) && this.certificatesType === this.columns5[0]) {
          this.$notify({
          message: '身份证号码格式不正确',
          type: 'warning'
        });
          this.isSubmit = false
          return false
        }
      }
      if (this.type === this.columns[1] && (this.distributor.certificates_no == null || this.distributor.certificates_no.trim() === '')) {
        this.$notify({
          message: '证件号码不能为空',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }
      if (this.type === this.columns[0]) {
        if (!this.distributor.identity_pic_positive) {
          this.$notify({
            message: '人像面不能为空',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        if (!this.distributor.identity_pic_negative) {
          this.$notify({
            message: '国微面不能为空',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        if (this.distributor.contacts_phone == null || this.distributor.contacts_phone.trim() === '') {
          this.$notify({
            message: '手机号码不能为空',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        if (!Number(this.distributor.contacts_phone) || this.distributor.contacts_phone.indexOf('.') !== -1) {
          this.$notify({
            message: '手机号码只能输入数字',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        if (this.distributor.contacts_phone.length < 8 || this.distributor.contacts_phone.length > 20) {
          this.$notify({
            message: '手机号码长度应为8~20，并且只能输入数字',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
      }
      if (this.type === this.columns[1]) {
        if (!this.distributor.certificates_pic) {
          this.$notify({
            message: '证件不能为空',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        if (this.distributor.contacts_person == null || this.distributor.contacts_person.trim() === '') {
          this.$notify({
            message: '联系人不能为空',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        if (this.distributor.contacts_phone == null || this.distributor.contacts_phone.trim() === '') {
          this.$notify({
            message: '手机号码不能为空',
            type: 'warning'
          });
          this.isSubmit = false
          return false
        }
        const reg = /^1[3456789]\d{9}$/
        if (!reg.test(this.distributor.contacts_phone)) {
          this.$notify({
            message: '手机号码格式不正确',
            type: 'warning'
          });
          this.isSubmit = false
          return false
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
        this.$notify({
          message: '您未同意分销商条款',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }

      if (this.distributor.bank_name == null || this.distributor.bank_name.trim() === '') {
        this.$notify({
          message: '所属银行不能为空',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }

      if (this.distributor.account_no == null || this.distributor.account_no.trim() === '') {
        this.$notify({
          message: '卡号不能为空',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }

      if (this.distributor.account_name == null || this.distributor.account_name.trim() === '') {
        this.$notify({
          message: '持卡人不能为空',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }

      if (this.type === this.columns[0] && this.distributor.account_name !== this.distributor.name) {
        this.$notify({
          message: '持卡人姓名必须与申请分销商的姓名相同',
          type: 'warning'
        });
        this.isSubmit = false
        return false
      }

      if (this.type === this.columns[1]) {
        this.distributor.distributor_type = 0
        if (this.companyType === this.columns4[0]) {
          this.distributor.company_type = 0
        } else {
          this.distributor.company_type = 1
        }
        this.distributor.certificates_type = 0
      } else {
        this.distributor.distributor_type = 1
        this.distributor.contacts_person = null
        // this.distributor.contacts_phone = null;
        this.distributor.company_type = null

        let ist = true
        for (let i = 0; i < 7; i++) {
          if (this.certificatesType === this.columns5[i]) {
            this.distributor.certificates_type = Number(i + 1)
            ist = false
          }
        }
        if (ist) {
          this.distributor.certificates_type = 8
        }
      }
      const response = await saveDistributor(this.distributor)
      if (response.body.success) {
        this.$notify({
          message: '分销商申请成功',
          type: 'success'
        });
        // this.$router.back()
        this.isSubmit = false
      } else {
        this.$notify({
          message: '分销商申请失败',
          type: 'warning'
        });
        // this.$router.back()
        this.isSubmit = false
      }
    },
    goProtocol(obj) {
      // this.$router.push({ name: 'Protocol', query: { contentType: obj }})
      const routeData = this.$router.resolve({
        name: 'ShoppingProcess',
        query: { contentType: obj }
      })
      window.open(routeData.href, '_blank')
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
.userDistributor{
  .h2{
    font-size: 18px;
    color: #000;
    margin-bottom: 10px;
    margin-top: 40px;
  }
  .p1{
    font-size: 14px;
    color: #666;
    margin-bottom: 20px;
  }
  .userDistributor_form::v-deep{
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
        margin-top: 0;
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

}
</style>
