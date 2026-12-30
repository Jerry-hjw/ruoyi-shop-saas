<template>
  <div class="orderDetail">
    <div class="layout">
      <div class="orderDetail_top">
        当前位置： <span>个人中心</span>> <span class="span1" @click="go('/user/order')">我的订单</span>> <span class="span2">订单详情</span>
      </div>
      <div class="border orderDetail_info marginb">
        <div style="display: none;" class="success-header">
          <i class="el-icon-success icon" />
          <div class="success-header-right">
            <div>恭喜您</div>
          </div>
        </div>
        <div class="subTitle">
          <span v-if="payType == 3">转账信息</span>
          <span v-if="payType == 10">{{ title }}</span>
        </div>
        <template v-if="payType == 3">
          <!--          <p class="p2">订单已提交，请尽快汇款并上传凭证</p>-->
          <p class="p2">公司名称：{{ orderConfig.order_company }}</p>
          <p class="p2">开户行：{{ orderConfig.order_deposit }}</p>
          <p class="p2">
            <span>账号：{{ orderConfig.order_bank_account }}</span>
            <span
              v-clipboard:copy="
                '公司名称:' +
                  orderConfig.order_company +
                  '\n' +
                  '开户行:' +
                  orderConfig.order_deposit +
                  '\n' +
                  '账号:' +
                  orderConfig.order_bank_account
              "
              v-clipboard:success="onCopy"
              v-clipboard:error="onError"
              size="20"
            ><el-button
              style="margin-left:10px;"
              type="primary"
            >复制</el-button></span>
          </p>
        </template>
        <template v-if="payType == 10">
          <p class="p2">支票抬头：酒微倉數字化科技網絡有限公司</p>
        </template>
      </div>
      <div v-if="payType == 3" class="border orderDetail_info">
        <div class="subTitle">银行凭证</div>
        <div class="userVrified_form">
          <el-form ref="form" :model="order" label-width="120px" :show-message="false">
<!--            <el-form-item label="汇款单号" :required="true">
              <el-input
                v-model="order.remittance_order_no"
                :readonly="readonly"
              />
            </el-form-item>
            <el-form-item label="汇款银行账号" :required="true">
              <el-input
                v-model="order.remittance_bank_account"
                :readonly="readonly"
              />
            </el-form-item>
            <el-form-item label="汇款金额" :required="true">
              <el-input
                v-model="order.remittance_amount"
                type="number"
                :readonly="readonly"
              />
            </el-form-item>-->
            <el-form-item label="汇款人姓名"
                          :required=true
                          >
              <el-input
                v-model="order.remittance_bank_account"
                placeholder="请输入汇款人姓名"
                :rules="[{ required: true}]"
                :readonly="readonly"
                class="input"
              />

            </el-form-item>
            <el-form-item label="汇款凭证" :required="true">
              <span class="picview" @click="handlePictureCardPreview">
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  :http-request="afterUpload"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :before-upload="beforeAvatarUpload"
                  :disabled="readonly"
                >
                  <img v-if="order.remittance_certificate" :src="order.remittance_certificate | getImg" class="avatar">
                  <img v-else src="~@/assets/icons/icon_update.png" class="avatar">
                </el-upload>
                <div>上传凭证</div>
              </span>

            </el-form-item>
            <el-form-item v-if="order.status === 0">
              <el-button :disabled="!canSave" type="primary" @click="onSubmit">{{ canSave ? '保存':'图片上传中....' }}</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
      <div v-if="payType == 10" class="border orderDetail_info">
        <div class="userVrified_form">
          <el-form ref="form" :model="order" label-width="120px" :show-message="false">
            <el-form-item label="支票凭证" :required="true">
              <span class="picview" @click="handlePictureCardPreview">
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  :http-request="afterUpload"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :before-upload="beforeAvatarUpload"
                  :disabled="readonly"
                >
                  <img v-if="order.remittance_certificate" :src="order.remittance_certificate | getImg" class="avatar">
                  <img v-else src="~@/assets/icons/icon_update.png" class="avatar">
                </el-upload>
              </span>

            </el-form-item>
            <el-form-item v-if="order.status === 0">
              <el-button :disabled="!canSave" type="primary" @click="onSubmit">{{ canSave ? '保存':'图片上传中....' }}</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    <el-dialog :visible.sync="dialogVisible">
      <img width="100%" :src="order.remittance_certificate | getImg" alt="">
    </el-dialog>
  </div>
</template>

<script>
import { uploadCertificate, getCertificate } from '@/api/shop/order'
import { getImgUrl, getApiServerUrl } from '@/api/api'
import { uploadPic } from '@/api/shop/distributor'
import { getSysConfig } from '@/api/shop/common'
import { getConfig } from '@/api/shop/paySuccess'
import Compressor from 'compressorjs'
import { mapActions } from 'vuex'
export default {
  name: 'UploadRemittanceCertificate',
  components: {},
  props: [],
  data() {
    return {
      canSave: true,
      warehouseType: null,
      payType: 3,
      orderConfig: {},
      setIconAction: undefined,
      baseUrl: undefined,
      picUrl: undefined,
      fileList: '',
      isEdit: false,
      id: null,
      type: 0,
      readonly: false,
      order: {
        id: null,
        remittance_order_no: null,
        remittance_bank_account: null,
        remittance_amount: 0,
        remittance_certificate: null,
        status: null
      },
      fileMaxSize: 500 * 1024,
      fileNameMaxLength: 100,
      title: '银行凭证',
      dialogImageUrl: '',
      dialogVisible: false,
      disabled: false
    }
  },
  computed: {},
  async mounted() {
    this.baseUrl = getApiServerUrl()
    this.picUrl = getImgUrl()
    this.setIconAction = this.baseUrl + '/distributor/savePic'
    await this.getFMaxSizeAndMaxLength('file.max.size', 'file.name.max.length')
    this.initOrder()
  },
  methods: {
    ...mapActions([
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    async initOrder() {
      this.order.id = this.$route.query.id
      this.warehouseType = this.$route.query.warehouseType
      const response = await getCertificate({ id: this.order.id })
      this.order = response.body
      this.payType = this.order.pay_type
      if (this.payType === 10) {
        this.title = '支票'
      }
      if (response.body.remittance_certificate) {
        // const path = this.getImg(response.body.remittance_certificate)
        this.fileList = response.body.remittance_certificate
      }
      if (this.order.status !== 0) {
        this.readonly = true
      }
      await this.initOrderConfig(this.warehouseType)
    },
    async getFMaxSizeAndMaxLength(value) {
      const response = await getSysConfig({ key: value })
      this.fileMaxSize = parseInt(response.body.value) * 1024 * 1000
      this.fileNameMaxLength = parseInt(response.body.value)
    },
    async initOrderConfig(warehouseType) {
      const response = await getConfig(warehouseType)
      this.orderConfig = response.body
    },
    onCopy() {
      this.$notify({
        message: '复制成功',
        type: 'success'
      })
    },
    onError() {
      this.$notify({
        message: '复制失败',
        type: 'warning'
      })
    },
    handlePictureCardPreview() {
      if (this.readonly) {
        this.dialogVisible = true
      }
    },
    handleRemove() {},
    async onSubmit() {
      if (this.payType === 3) {
        /*if (!this.order.remittance_order_no) {
          this.$notify({
            message: '单号不能为空',
            type: 'warning'
          })
          return false
        }*/
/*        if (!this.order.remittance_bank_account) {
          this.$notify({
            message: '银行账号不能为空',
            type: 'warning'
          })
          return false
        }*/
        if (this.order.remittance_bank_account.length > 200) {
          this.$notify({type: 'warning', message: '汇款人姓名最多200个字符'});
          return false;
        }
        /*if (!this.order.remittance_amount) {
          this.$notify({
            message: '汇款金额不能为空',
            type: 'warning'
          })
          return false
        }
        if (Number(this.order.remittance_amount) > 99999999) {
          this.$notify({
            message: '汇款金额最大为99,999,999元',
            type: 'warning'
          })
          return false
        }
        if (this.order.remittance_order_no?.length > 200) {
          this.$notify({
            message: '单号最多200个字符',
            type: 'warning'
          })
          return false
        }*/
  /*      if (this.order.remittance_bank_account?.length > 200) {
          this.$notify({
            message: '银行账号最多200个字符',
            type: 'warning'
          })
          return false
        }*/
        this.order.remittance_order_no = this.order.remittance_bank_account;
      }
      if (!this.order.remittance_certificate) {
        this.$notify({
          message: '上传凭证不能为空',
          type: 'warning'
        })
        return false
      }
      const response = await uploadCertificate(this.order)
      if (response.head.code === '00') {
        this.$notify({
          message: '上传凭证成功',
          type: 'success'
        })
        this.go('/user/order')
        // this.$router.back(-1)
      } else {
        this.$notify({
          message: response.head.message,
          type: 'warning'
        })
      }
    },
    beforeAvatarUpload(file) {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'

      if (!isJPG) {
        this.$notify({
          message: '上传头像图片只能是 JPG/PNG 格式!',
          type: 'warning'
        })
      }
      return isJPG
    },
    afterUpload(file) {
      const url = this.setIconAction
      const that = this
      that.canSave = false
      new Compressor(file.file, {
        quality: 0.4, async success(file) {
          const formData = new FormData()
          formData.append('file', file, file.name)
          that.loadingOpen()
          const response = await uploadPic(url, formData)
          that.loadingStop()
          if (!response.body.success) {
            that.$notify({
              message: '上传图片失败',
              type: 'warning'
            })

            return
          }
          that.order.remittance_certificate = response.body.pic_url
          that.canSave = true
        }
      })
    },
    handleAvatarSuccess() {

    }
  }
}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.orderDetail::v-deep {
  background: #fff;
  padding-bottom: 50px;
  .orderDetail_top {
    padding-top: 30px;
    font-size: 15px;
    color: #999;
    letter-spacing: 0.5px;
    margin-bottom: 25px;
    .span2{
      color: #000;
      display: inline-block;
    }
    .span1{
      cursor: pointer;
      text-decoration:underline;
      color:#555;
    }
    span{
      margin: 0 5px;
    }
  }
  .orderDetail_title {
    font-size: 24px;
    color: #000;
    margin-bottom: 10px;
  }
  .border {
    border: 1px solid #ddd;
    padding: 25px;
    margin-bottom: 15px;
    background: #fff;
  }
  .orderDetail_state {
    display: flex;
    align-items: center;
    font-size: 16px;
    color: #000;
    i {
      width: 45px;
      height: 45px;
      display: inline-block;
      background: url(~@/assets/icons/icon_success.png);
      background-position: center center;
      background-size: contain;
      background-repeat: no-repeat;
      display: inline-block;
      margin-right: 20px;
    }
  }

  .orderDetail_info {
    .p1 {
      margin-bottom: 10px;
      font-size: 14px;
      color: #333;
    }
    .p2 {
      margin-bottom: 10px;
      font-size: 14px;
      color: #666;
    }
  }
  .amount-red {
    color: #e62129 !important;
  }
  .marginb {
    margin-bottom: 30px;
  }
  .avatar {
    width: 100px;
    height: 100px;
    display: block;
  }
  .avatar-uploader .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    width: 100px;
    height: 100px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .success-header{
    display: flex;
    align-items: center;
    padding-bottom: 30px;
    margin-bottom: 30px;
    border-bottom: 1px solid #ddd;
    .icon{
      font-size: 70px;
      color: #3cc56d;
      margin-right: 10px;
    }
    .success-header-right{
      font-size: 18px;
      color: #000
    }
  }
  .subTitle{
    font-size: 20px;
    color: #000;
    margin-bottom: 20px;
  }
  .picview{
    display: inline-block;
  }
}
.input{
  width:300px
}
</style>
