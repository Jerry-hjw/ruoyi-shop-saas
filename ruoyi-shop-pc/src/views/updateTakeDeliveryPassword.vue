<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu />
      </div>
      <div class="user_main changePassword">
        <h1 class="h1">
          <template v-if="type == 1">设置</template><template v-else>修改</template>提货密码
        </h1>
        <div class="changePassword_form">
          <el-form ref="form" :model="updateForm" label-width="120px">
            <el-form-item label="手机号">
              <el-input v-model="updateForm.phone">
                <el-select slot="prepend" v-model="updateForm.area_code" style="width: 100px;" placeholder="请选择">
                  <el-option
                    v-for="item in columns"
                    :key="item.value"
                    :label="item.text"
                    :value="item.value"
                  />
                </el-select>
              </el-input>
            </el-form-item>
            <el-form-item label="验证码">
              <el-input v-model="updateForm.smsCode" maxlength="6" placeholder="输入验证码">
                <div slot="append">
                  <span v-show="verifyCode.show" class="code" @click="getVerificationCode">获取验证码</span>
                  <span v-show="!verifyCode.show" class="codeDisabled">{{ verifyCode.count }}</span>
                </div>
              </el-input>
            </el-form-item>
            <el-form-item label="新密码" prop="password">
              <el-input v-model="updateForm.password" show-password :maxlength="6" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="updateForm.confirmPassword" show-password :maxlength="6" />
            </el-form-item>
            <el-form-item v-if="type == 1 && is_take_password_by_delivery_hide == 'true'" label-width="250px" label="申请提货是否需要输入提货密码：">
              <el-switch
                v-model="is_take_password_by_delivery"
                active-color="#f00"
              />
            </el-form-item>
            <el-form-item v-if="type == 1" label-width="250px" label="查看提货码是否需要输入提货密码：">
              <el-switch
                v-model="is_take_password_by_qrcode"
                active-color="#f00"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="forget()">确定</el-button>
            </el-form-item>
          </el-form>
        </div>
        <h1 class="h1 marginT">
          提货密码选项设置
        </h1>
        <div class="changePassword_form" />
        <el-form>
          <el-form-item v-if="is_take_password_by_delivery_hide == 'true'" label="申请提货是否需要输入提货密码：">
            <el-switch
              v-model="is_take_password_by_delivery"
              active-color="#f00"
            />
          </el-form-item>
          <el-form-item label="查看提货码是否需要输入提货密码：">
            <el-switch
              v-model="is_take_password_by_qrcode"
              active-color="#f00"
            />
          </el-form-item>

          <el-button type="primary" @click="onSubmit()">保存</el-button>

        </el-form>
      </div>
    </div>
  </div>
</template>

<script>

import { mapActions } from 'vuex'
import UserMenu from '@/components/userMenu'
import { updateTakeDeliveryPassword } from '@/api/shop/forget'
import { getMemberInfo, modifyTakePasswordSelect } from '@/api/shop/personal'
import { getVerificationCode } from '@/api/shop/verificationCode'
import { getSysConfig } from '@/api/shop/common'

export default {
  name: 'UpdateTakeDeliveryPassword',
  components: {
    UserMenu
  },
  props: [],
  data() {
    return {
      updateForm: {
        phone: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        area_code: 86,
        oldPassword: null
      },
      verifyCode: {
        show: true,
        count: 0,
        timer: null
      },
      columns: [{ text: '+86', value: '86' },{ text: '+65', value: '65' }, { text: '+853', value: '853' }, { text: '+852', value: '852' }],
      memberObj: {},
      type: null,
      is_take_password_by_qrcode: null,
      is_take_password_by_delivery: null,
      columns1: [{ text: '否', value: 0 }, { text: '是', value: 1 }],
      columns2: [{ text: '否', value: 0 }, { text: '是', value: 1 }],
      is_take_password_by_delivery_hide: null
    }
  },
  computed: {
  },
  async mounted() {
    this.type = this.$route.query.type
    await this.initMember()
    await this.getDeliveryHide('is.take.password.by.delivery.enable')
  },
  deactivated() {
    if (this.verifyCode.timer) {
      clearInterval(this.verifyCode.timer)
      this.verifyCode.timer = null
    }
    this.reset()
  },
  destroyed() {
    if (this.verifyCode.timer) {
      clearInterval(this.verifyCode.timer)
      this.verifyCode.timer = null
    }
    this.reset()
  },
  methods: {
    ...mapActions([
      'loadingOpen',
      'loadingStop',
      'loadingHide'
    ]),
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    reset() {
      this.updateForm = {
        phone: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        area_code: 86,
        oldPassword: null
      }
      this.verifyCode = {
        show: true,
        count: 0,
        timer: null
      }
      this.memberObj = {}
      this.type = null
      this.is_take_password_by_qrcode = null
      this.is_take_password_by_delivery = null
      this.is_take_password_by_delivery_hide = null
    },
    async initMember() {
      this.updateForm = {
        phone: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        area_code: 86,
        oldPassword: null
      }
      this.loadingOpen()
      const response = await getMemberInfo()
      this.loadingStop()
      this.memberObj = response.body
      this.updateForm.phone = this.memberObj.phone
      this.is_take_password_by_delivery = !!this.memberObj.is_take_password_by_delivery
      this.is_take_password_by_qrcode = !!this.memberObj.is_take_password_by_qrcode
    },
    async getDeliveryHide(value) {
      this.loadingOpen()
      const response = await getSysConfig({ key: value })
      this.loadingStop()
      this.is_take_password_by_delivery_hide = response.body.value
    },
    getText(value) {
      if (value == null) {
        return value
      } else if (value === 0) {
        return '否'
      } else {
        return '是'
      }
    },
    async forget() {
      const that = this
      const isApprove = this.checkForm()
      if (isApprove) {
        const params = {
          password: that.updateForm.password,
          phone: that.updateForm.phone,
          sms_code: that.updateForm.smsCode,
          area_code: that.updateForm.area_code,
          old_password: that.updateForm.oldPassword,
          is_take_password_by_delivery: that.is_take_password_by_delivery ? 1 : 0,
          is_take_password_by_qrcode: that.is_take_password_by_qrcode ? 1 : 0
        }
        this.loadingOpen()
        const response = await updateTakeDeliveryPassword(params)
        this.loadingStop()
        const code = response.head.code
        const message = response.head.message
        if (code === '00') {
          const type = this.$route.query.type
          this.$alert('修改成功', '', {
            confirmButtonText: '确定',
            callback: async action => {
              if (type === 1) {
                that.$router.back()
              } else {
                await that.initMember()
                await that.getDeliveryHide('is.take.password.by.delivery.enable')
              }
            }
          })
        } else {
          this.$notify({
            message: message,
            type: 'warning'
          })
        }
      }
    },
    async getVerificationCode() {
      if (!this.updateForm.phone || this.updateForm.phone == null) {
        this.$notify({
          message: '请输入手机号码',
          type: 'warning'
        })
        return
      }
      this.loadingOpen()
      const response = await getVerificationCode({ phone: this.updateForm.phone, area_code: this.updateForm.area_code, type: 2 })
      this.loadingStop()
      const code = response.head.code
      const message = response.head.message
      if (code === '00') {
        this.$notify({
          message: '验证码发送成功',
          type: 'success'
        })
        this.countDown()
      } else {
        this.$notify({
          message: message,
          type: 'warning'
        })
      }
    },
    countDown() {
      const TIME_COUNT = 60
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
    checkForm() {
      let isApprove = false
      const takePasswordReg = '^[0-9]*$'
      const phone = this.updateForm.phone
      const smsCode = this.updateForm.smsCode
      const password = this.updateForm.password
      const confirmPassword = this.updateForm.confirmPassword

      if (phone === null || phone.trim() === '') {
        this.$notify({
          message: '手机号码不能为空',
          type: 'warning'
        })
      } else if (smsCode === null || smsCode.trim() === '') {
        this.$notify({
          message: '验证码不能为空',
          type: 'warning'
        })
      } else if (password === null || password.trim() === '') {
        this.$notify({
          message: '新密码不能为空',
          type: 'warning'
        })
      } else if (password.match(takePasswordReg) == null || password.length !== 6) {
        this.$notify({
          message: '提货密码只能为六位数字',
          type: 'warning'
        })
      } else if (confirmPassword === null || confirmPassword.trim() === '') {
        this.$notify({
          message: '确认新密码不能为空',
          type: 'warning'
        })
      } else if (password !== confirmPassword) {
        this.$notify({
          message: '确认密码应该与新密码相等',
          type: 'warning'
        })
      } else {
        isApprove = true
      }
      return isApprove
    },
    async onSubmit() {
      var params = {
        is_take_password_by_delivery: this.is_take_password_by_delivery ? 1 : 0,
        is_take_password_by_qrcode: this.is_take_password_by_qrcode ? 1 : 0
      }
      this.loadingOpen()
      const response = await modifyTakePasswordSelect(params)
      this.loadingStop()
      const code = response.head.code
      if (code === '00') {
        this.$notify({ type: 'success', message: '修改成功' })
        await this.initMember()
        await this.getDeliveryHide('is.take.password.by.delivery.enable')
      } else {
        this.$notify({ type: 'warning', message: response.head.message })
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
.changePassword::v-deep{
  .changePassword_form{
    padding-top: 20px;
    width: 100%;
    max-width: 500px;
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
  .code{
    cursor: pointer;
  }

}
.marginT{
  margin-top: 30px;
}
</style>
