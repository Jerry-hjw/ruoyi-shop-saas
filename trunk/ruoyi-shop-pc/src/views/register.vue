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
            用户注册
          </h1>
          <div class="register_form_div">
            <el-input
              v-model="signUpForm.phone"
              placeholder="输入手机号码"
            >
              <div
                slot="prepend"
                style="display:flex"
              >
                <span class="i icon_phone" />
                <span
                  slot="prefix"
                  class="must must1"
                >*</span>
                <el-select
                  v-model="signUpForm.areaCode"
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
              v-model="signUpForm.smsCode"
              placeholder="输入验证码"
              maxlength="6"
            >
              <span
                slot="prefix"
                class="i icon_code"
              />
              <span
                slot="prefix"
                class="must"
              >*</span>
              <div slot="suffix">
                <span
                  v-show="verifyCode.show"
                  class="get_verification"
                  @click="getVerificationCode"
                >获取验证码</span>
                <span
                  v-show="!verifyCode.show"
                  class="get_verification"
                >{{ verifyCode.count }}</span>
              </div>
            </el-input>
            <el-input
              v-model="signUpForm.password"
              placeholder="密码需包含字母和数字，在8~20位之间"
              show-password
            >
              <span
                slot="prefix"
                class="i icon_password"
              />
              <span
                slot="prefix"
                class="must"
              >*</span>
            </el-input>
            <el-input
              v-model="signUpForm.confirmPassword"
              placeholder="确认密码"
              show-password
            >
              <span
                slot="prefix"
                class="i icon_password"
              />
              <span
                slot="prefix"
                class="must"
              >*</span>
            </el-input>
            <el-input
              v-model="signUpForm.username"
              placeholder="您的用户名"
            >
              <span
                slot="prefix"
                class="i icon_username"
              />
              <span
                slot="prefix"
                class="must"
              >*</span>
            </el-input>
            <el-input
              v-model="signUpForm.invitationCode"
              :disabled="isNomination"
              placeholder="推荐码（没推荐人无需填写）"
            >
              <span
                slot="prefix"
                class="i icon_recommend"
              />
            </el-input>
            <el-input
              v-model="signUpForm.takeDeliveryPassword"
              placeholder="输入6位纯数字提货密码（选填）"
              show-password
            >
              <span
                slot="prefix"
                class="i icon_password"
              />
            </el-input>
            <el-input
              v-model="signUpForm.confirmTakeDeliveryPassword"
              placeholder="确认提货密码"
              show-password
            >
              <span
                slot="prefix"
                class="i icon_password"
              />
            </el-input>
            <el-input
              v-model="signUpForm.imageCode"
              placeholder="输入图形验证码"
            >
              <span
                slot="prefix"
                class="i icon_code"
              />
              <span
                slot="prefix"
                class="must"
              >*</span>
              <div slot="suffix" class="verification_img">
                <img
                  :src="codeUrl"
                  class="imgcode"
                  @click="getCode"
                >
              </div>
            </el-input>

            <el-button
              type="primary"
              @click="signUp"
            >注册</el-button>
            <div class="features flexContainer flexBetween">
              <div style="line-height:24px;color:#333;opacity: 0.5;">
                <i
                  class="el-icon-warning-outline"
                  style="color: red;"
                />
                提货密码可保障您的货物安全，注册后可在“个人中心 - 设置”页面进行设置。
              </div>
            </div>
            <div class="register_form_other">
              登录注册表示同意 <span @click="goProtocol('usage.rules.content')">用户协议</span>、<span @click="goProtocol('privacy.policy.content')">隐私政策</span>
            </div>
          </div>
        </div>
      </div>

    </div>
    <Copyright />
  </div>
</template>

<script>
import { getVerificationCode } from '@/api/shop/verificationCode'
import { signUp, getImageCode } from '@/api/shop/signUp'
import { signUpLogin } from '@/api/shop/login'
import { setToken } from '@/utils/auth'
import { getSysConfig } from '@/api/shop/common'
import Cookies from 'js-cookie'
import HeaderTop from '@/components/headerTop'
import Copyright from '@/components/copyright'
import { mapActions } from 'vuex'

export default {
  name: 'Register',
  components: {
    HeaderTop,
    Copyright
  },
  props: [],
  data() {
    return {
      codeUrl: '',
      signUpForm: {
        phone: null,
        invitationCode: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        username: null,
        areaCode: 86,
        imageCode: null,
        uuid: null,
        takeDeliveryPassword: null,
        confirmTakeDeliveryPassword: null
      },

      verifyCode: {
        show: true,
        count: 0,
        timer: null
      },
      time: 20,
      showPicker: false,
      isSubmit: false,
      isNomination: false
    }
  },
  computed: {
  },
  async mounted() {
    await this.getUrlParam()
    await this.getTime()
    await this.getCode()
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
    back() {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page)
    },
    reset() {
      this.signUpForm = {
        phone: null,
        invitationCode: null,
        password: null,
        confirmPassword: null,
        smsCode: null,
        username: null,
        areaCode: 86,
        imageCode: null,
        uuid: null,
        takeDeliveryPassword: null,
        confirmTakeDeliveryPassword: null
      }

      this.verifyCode = {
        show: true,
        count: 0,
        timer: null
      }
      this.time = 20
      this.showPicker = false
      this.isSubmit = false
      this.isNomination = false
    },
    getUrlParam() {
      if (Cookies.get('invitationCode')) {
        this.isNomination = true
        this.signUpForm.invitationCode = Cookies.get('invitationCode')
      }
      const distributorCode = this.$route.query.distributorCode
      if (distributorCode != null) {
        this.isNomination = true
        this.signUpForm.invitationCode = distributorCode
        Cookies.set('invitationCode', distributorCode, { expires: 1 })
      }
    },
    async getCode() {
      this.loadingOpen()
      const response = await getImageCode()
      this.codeUrl = `data:image/gif;base64,${response.body.img}`
      this.signUpForm.uuid = response.body.uuid
      this.loadingStop()
    },
    async getVerificationCode() {
      this.loadingOpen()
      const response = await getVerificationCode({ phone: this.signUpForm.phone, area_code: this.signUpForm.areaCode, type: 1 })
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
    /**
     * 倒數
     */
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
    async getTime() {
      const response = await getSysConfig({ key: 'sms.code.re-obtain.time.interval' })
      this.time = parseInt(response.body.value)
    },
    async signUp() {
      if (this.isSubmit) {
        this.$notify({
          message: '请勿重复注册',
          type: 'warning'
        })
        // Notify({ type: 'warning', message: '请勿重复注册' })
        return
      }
      const that = this
      const isApprove = this.checkForm()
      if (!isApprove) { return }
      const params = {
        invitation_code: that.signUpForm.invitationCode,
        username: that.signUpForm.username,
        password: that.signUpForm.password,
        phone: that.signUpForm.phone,
        sms_code: that.signUpForm.smsCode,
        area_code: that.signUpForm.areaCode,
        image_code: that.signUpForm.imageCode,
        uuid: that.signUpForm.uuid,
        take_delivery_password: that.signUpForm.takeDeliveryPassword
      }
      this.isSubmit = true
      this.loadingOpen()
      const response = await signUp(params)
      this.loadingStop()
      const code = response.head.code
      const message = response.head.message
      if (code === '00') {
        this.$notify({
          message: '注册成功',
          type: 'success'
        })
        // Notify({ type: 'success', message: '注册成功' })
        const responseSignUpLogin = await signUpLogin({
          phone: that.signUpForm.phone,
          password: that.signUpForm.password,
          area_code: that.signUpForm.areaCode
        })
        const code = responseSignUpLogin.head.code
        const message = responseSignUpLogin.head.message
        if (code === '00') {
          setToken(responseSignUpLogin.body.token)
          this.$notify({
            message: '登录成功',
            type: 'success'
          })
          // Notify({ type: 'success', message: '登录成功' })
          this.$router.push({ path: '/index' })
        } else {
          this.$notify({
            message: message,
            type: 'warning'
          })
          // Notify({ type: 'warning', message: message })
        }
        // that.$router.push({ name: 'login' })
      } else {
        this.$notify({
          message: message,
          type: 'warning'
        })
        // Notify({ type: 'warning', message: message })
        if (message === '图形验证码不正确' || message === '图形验证码已过期') {
          this.getCode()
          this.signUpForm.imageCode = ''
        }
      }
      this.isSubmit = false
    },
    checkForm() {
      let isApprove = false

      const passwordReg = '^(?![0-9]+$)(?![a-z]+$)(?![A-Z]+$)[0-9A-Za-z]{8,20}$'
      const takePasswordReg = '^[0-9]*$'
      const usernameReg = '/^\\p{Emoji}+$/u'
      const reg = /^((\d{11})|^((\d{6,8}))$)$/
      const phone = this.signUpForm.phone
      const smsCode = this.signUpForm.smsCode
      const password = this.signUpForm.password
      const confirmPassword = this.signUpForm.confirmPassword
      const username = this.signUpForm.username
      const imageCode = this.signUpForm.imageCode
      const takeDeliveryPassword = this.signUpForm.takeDeliveryPassword
      const confirmTakeDeliveryPassword = this.signUpForm.confirmTakeDeliveryPassword
      if (phone === null || phone.trim() === '') {
        this.$notify({
          message: '手机号码不能为空',
          type: 'warning'
        })
      } else if (!reg.test(phone)) {
        this.$notify({
          message: '手机号码格式不正确',
          type: 'warning'
        })
      } else if (takeDeliveryPassword != null && takeDeliveryPassword.trim() !== '' && (takeDeliveryPassword.match(takePasswordReg) == null || takeDeliveryPassword.length !== 6)) {
        this.$notify({
          message: '提货密码只能为六位数字',
          type: 'warning'
        })
      } else if (smsCode === null || smsCode.trim() === '') {
        this.$notify({
          message: '验证码不能为空',
          type: 'warning'
        })
      } else if (password === null || password.trim() === '') {
        this.$notify({
          message: '密码不能为空',
          type: 'warning'
        })
      } else if (password.match(passwordReg) == null) {
        this.$notify({
          message: '密码必须包含字母和数字，且在8~20位之间',
          type: 'warning'
        })
      } else if (confirmPassword === null || confirmPassword.trim() === '') {
        this.$notify({
          message: '确认密码不能为空',
          type: 'warning'
        })
      } else if (username === null || username.trim() === '' && username.match(usernameReg) == null) {
        this.$notify({
          message: '用户名不能为空',
          type: 'warning'
        })
      } else if (this.isEmojiCharacter(username)) {
        this.$notify({
          message: '用户名不能输入表情',
          type: 'warning'
        })
      } else if (username.length > 20) {
        this.$notify({
          message: '用户名最多二十个字符',
          type: 'warning'
        })
      } else if (password !== confirmPassword) {
        this.$notify({
          message: '确认密码应该与密码相等',
          type: 'warning'
        })
      } else if (takeDeliveryPassword != null && confirmTakeDeliveryPassword !== takeDeliveryPassword) {
        this.$notify({
          message: '确认提货密码应该与提货密码相等',
          type: 'warning'
        })
      } else if (imageCode === null || imageCode.toString().trim() === '') {
        this.$notify({
          message: '图形验证码不能为空',
          type: 'warning'
        })
      } else {
        isApprove = true
      }
      return isApprove
    },
    goProtocol(obj) {
      // this.$router.push({ name: 'Protocol', query: { contentType: obj }})
      const routeData = this.$router.resolve({
        name: 'ShoppingProcess',
        query: { contentType: obj }
      })
      window.open(routeData.href, '_blank')
    },
    // 效验字符串是否输入emoji表情
    isEmojiCharacter(substring) {
      for (let i = 0; i < substring.length; i++) {
        var hs = substring.charCodeAt(i)
        if (hs >= 0xd800 && hs <= 0xdbff) {
          if (substring.length > 1) {
            var ls = substring.charCodeAt(i + 1)
            var uc = ((hs - 0xd800) * 0x400) + (ls - 0xdc00) + 0x10000
            if (uc >= 0x1d000 && uc <= 0x1f77f) {
              return true
            }
          }
        } else if (substring.length > 1) {
          const ls = substring.charCodeAt(i + 1)
          if (ls == 0x20e3) {
            return true
          }
        } else {
          if (hs >= 0x2100 && hs <= 0x27ff) {
            return true
          } else if (hs >= 0x2B05 && hs <= 0x2b07) {
            return true
          } else if (hs >= 0x2934 && hs <= 0x2935) {
            return true
          } else if (hs >= 0x3297 && hs <= 0x3299) {
            return true
          } else if (hs == 0xa9 || hs == 0xae || hs == 0x303d || hs == 0x3030 ||
              hs == 0x2b55 || hs == 0x2b1c || hs == 0x2b1b ||
              hs == 0x2b50) {
            return true
          }
        }
      }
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
        background-position: 60% center;
      }
      .icon_phone {
        background-image: url(~@/assets/icons/icon_phone.png);
        background-size: 50% auto;
        height: 43px;
        margin-left: 3px;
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
  .must {
    line-height: 45px;
    position: absolute;
    display: inline-block;
    top: 0px;
    left: -2px;
    color: red;
  }
  .must1 {
    left: 2px;
    // top: 0px;
  }
  .features {
    line-height: 40px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 5px;
    margin-bottom: 10px;
  }
}
</style>
