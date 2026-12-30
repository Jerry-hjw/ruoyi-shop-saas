<template>
  <div class="register">
    <HeaderTop />
    <div class="login_header">
      <div class="layout">
        <div class="login_header_left">
          <img
            src="~@/assets/logo/logo_index.png"
            alt=""
            @click="go('/')"
          >
          欢迎注册
        </div>
        <div class="login_header_right">
          已有帐号? <span @click="go('/login')"> 请登录></span>
        </div>
      </div>

    </div>
    <div class="register_main">
      <div class="layout">
        <div class="register_form">
          <h1 class="h1">
            找回密码
          </h1>
          <div class="register_form_div">
            <el-input
              v-model="forgetForm.phone"
              placeholder="输入手机号"
            >
              <div
                slot="prepend"
                style="display:flex"
              >
                <span class="i icon_phone" />
                <el-select
                  v-model="forgetForm.area_code"
                  class="login_form_select"
                >
                  <el-option
                    label="+86"
                    value="86"
                  />
                  <el-option
                    label="+65"
                    value="65"
                  />
                  <el-option
                    label="+852"
                    value="852"
                  />
                  <el-option
                    label="+853"
                    value="853"
                  />
                </el-select>
              </div>
            </el-input>
            <el-input
              v-model="forgetForm.smsCode"
              placeholder="输入验证码"
              maxlength="6"
            >
              <span
                slot="prefix"
                class="i icon_code"
              />
              <div slot="suffix">
                <span v-show="verifyCode.show" class="get_verification" @click="getVerificationCode">获取验证码</span>
                <span v-show="!verifyCode.show" class="get_verification">{{ verifyCode.count }}</span>
              </div>
            </el-input>
            <el-input
              v-model="forgetForm.password"
              placeholder="输入新密码"
              show-password
            >
              <span
                slot="prefix"
                class="i icon_password"
              />
            </el-input>
            <el-input
              v-model="forgetForm.confirmPassword"
              placeholder="确认新密码"
              show-password
            >
              <span
                slot="prefix"
                class="i icon_password"
              />
            </el-input>
            <el-button type="primary" @click="forget">找回密码</el-button>
          </div>
        </div>
      </div>

    </div>
    <Copyright />
  </div>
</template>

<script>
import HeaderTop from '@/components/headerTop'
import Copyright from '@/components/copyright'
import { forget } from '@/api/shop/forget'
import { getVerificationCode } from '@/api/shop/verificationCode'
import { mapActions } from 'vuex'

export default {
  name: 'Forget',
  components: {
    HeaderTop,
    Copyright
  },
  props: [],
  data() {
    return {
      forgetForm: {
        phone: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        area_code: 86
      },
      verifyCode: {
        show: true,
        count: 0,
        timer: null
      }
    }
  },
  computed: {
  },
  async mounted() {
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
      'loadingOpen', // 打开
      'loadingStop', // 关闭
      'loadingHide' // 直接关闭
    ]),
    go(page) {
      this.$router.push(page)
    },
    reset() {
      this.forgetForm = {
        phone: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        area_code: 86
      }
      this.verifyCode = {
        show: true,
        count: 0,
        timer: null
      }
    },
    async forget() {
      const that = this
      const isApprove = this.checkForm()
      if (!isApprove) { return }
      const params = {
        password: that.forgetForm.password,
        phone: that.forgetForm.phone,
        sms_code: that.forgetForm.smsCode,
        area_code: that.forgetForm.area_code
      }
      this.loadingOpen()
      const response = await forget(params)
      this.loadingStop()
      const code = response.head.code
      const message = response.head.message
      if (code === '00') {
        this.$notify({
          message: '修改成功',
          type: 'success'
        })
        that.$router.push({ name: 'login' })
      } else {
        this.$notify({
          message: message,
          type: 'warning'
        })
      }
    },
    async getVerificationCode() {
      if (!this.forgetForm.phone || this.forgetForm.phone == null) {
        this.$notify({
          message: '请输入手机号码',
          type: 'warning'
        })
        return
      }
      this.loadingOpen()
      const response = await getVerificationCode({ phone: this.forgetForm.phone, area_code: this.forgetForm.area_code, type: 2 })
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
      const TIME_COUNT = 20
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
      const passwordReg = '^(?![0-9]+$)(?![a-z]+$)(?![A-Z]+$)[0-9A-Za-z]{8,20}$'
      const phone = this.forgetForm.phone
      const smsCode = this.forgetForm.smsCode
      const password = this.forgetForm.password
      const confirmPassword = this.forgetForm.confirmPassword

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
      } else if (password.match(passwordReg) == null) {
        this.$notify({
          message: '密码必须包含字母和数字，且在8~20位之间',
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
    }
  }

}
</script>

<style lang="scss" scoped>
@import "~@/styles/variables";
.register::v-deep {
  display: flex;
  flex-flow: column;
  height: 100vh;
  .login_header {
    box-shadow: 0px 0px 3px #aaa;
    .layout {
      padding: 10px 0;
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    .login_header_left {
      display: flex;
      align-items: center;
      font-size: 24px;
      font-weight: bold;
      img {
        height: 73px;
        margin-right: 20px;
        cursor: pointer;
      }
    }
    .login_header_right {
      font-size: 15px;
      color: #333;
      span {
        color: $redColor;
        cursor: pointer;
      }
    }
  }
  .register_main {
    flex: 1;
    .layout {
      display: flex;
      align-items: center;
      justify-content: center;
      height: 100%;
    }
    .register_form {
      width: 100%;
      max-width: 350px;
      .h1 {
        font-size: 24px;
        margin-bottom: 20px;
      }
      .register_form_div {
      }
      .el-input {
        margin-bottom: 10px;
        input {
          line-height: 45px;
          height: 45px;
        }
      }
      .i {
        width: 25px;
        height: 100%;
        display: inline-block;
        margin-left: -1px;
        background-position: center center;
        background-repeat: no-repeat;
      }
      .icon_phone {
        background-image: url(~@/assets/icons/icon_phone.png);
        background-size: 50% auto;
        height: 43px;
        margin-left: 2px;
      }
      .icon_password {
        background-image: url(~@/assets/icons/icon_password.png);
        background-size: 55% auto;
      }
      .icon_code {
        background-image: url(~@/assets/icons/icon_protect.png);
        background-size: 55% auto;
      }
      .icon_username {
        background-image: url(~@/assets/icons/icon_user.png);
        background-size: 55% auto;
      }
      .icon_recommend {
        background-image: url(~@/assets/icons/icon_recommend.png);
        background-size: 75% auto;
      }
      .el-input-group__prepend {
        background: #fff;
        padding: 0px;
      }
      .el-input-group__prepend + input {
        border-left: 0px;
      }
      .el-select {
        width: 90px;
        margin: -2px 0;
        .el-input {
          margin-bottom: 0px;
        }
      }
      .verification_img {
        height: calc(100% - 2px);
        margin-top: 1px;
        img {
          height: 100%;
          width: 100%;
          cursor: pointer;
        }
      }
      .el-button {
        width: 100%;
        height: 40px;
        margin-bottom: 20px;
        margin-top: 5px;
      }
      .get_verification {
        line-height: 45px;
        cursor: pointer;
        margin-right: 5px;
        color: $redColor;
      }
      .register_form_other {
        font-size: 14px;
        text-align: center;
        color: #333;
        span {
          text-decoration: underline;
          cursor: pointer;
        }
      }
    }
  }
}
</style>
