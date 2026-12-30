<template>
  <div class="login">
    <HeaderTop />
    <div class="login_header">
      <div class="layout">
        <div class="login_header_left">
          <img
            src="~@/assets/logo/logo_index.png"
            alt=""
            @click="go('/')"
          >
          欢迎登录
        </div>
        <div class="login_header_right">
          还没帐号? <span @click="go('/register')"> 请注册></span>
        </div>
      </div>
    </div>
    <div class="login_main">
      <div class="layout">
        <div class="login_form">
          <h1 class="h1">
            手机号登录
          </h1>
          <div class="login_form_div">
            <el-input
              v-model="loginForm.phone"
              placeholder="输入手机号"
            >
              <div
                slot="prepend"
                style="display:flex"
              >
                <span class="i icon_phone" />
                <el-select
                  v-model="loginForm.area_code"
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
              v-if="loginStatus === 'sms'"
              v-model="loginForm.smsCode"
              placeholder="输入验证码"
              maxlength="6"
            >
              <span
                slot="prefix"
                class="i icon_code"
              />
              <div
                slot="suffix"
                class="verification_img"
              >
                <span
                  v-show="verifyCode.show"
                  class="code"
                  @click="getVerificationCode"
                >获取验证码</span>
                <span
                  v-show="!verifyCode.show"
                  class="codeing"
                >{{ verifyCode.count }}</span>
              </div>
            </el-input>
            <div v-else>
              <el-input
                v-model="loginForm.password"
                placeholder="请输入密码"
                show-password
              >
                <span
                  slot="prefix"
                  class="i icon_password"
                />
              </el-input>
              <el-input
                v-model="loginForm.imageCode"
                placeholder="输入验证码"
                maxlength="4"
              >
                <span
                  slot="prefix"
                  class="i icon_code"
                />
                <div
                  slot="suffix"
                  class="verification_img"
                >
                  <img
                    :src="codeUrl"
                    @click="getCode"
                  >
                </div>
              </el-input>
            </div>

            <el-button
              type="primary"
              @click="handleLogin"
            >登 录</el-button>
            <div class="login_form_other">
              <span
                v-if="loginStatus === 'sms'"
                class="span1"
                @click="loginToggle('password')"
              >密码登录</span>
              <span
                v-else
                class="span1"
                @click="loginToggle('sms')"
              >使用短信验证登录</span>
              <span
                class="span2"
                @click="go('/forget')"
              >忘记密码？</span>
            </div>
            <div
              v-if="loginStatus === 'password'"
              class="features flexContainer flexBetween"
            >
              <div style="line-height:24px;color:#333;opacity: 0.5;">
                <i
                  class="el-icon-warning-outline"
                  style="color: red;"
                />
                旧系统会员有绑定手机号码的，请通过短信验证登录并修改密码。如旧系统没有绑定手机号码的，请重新注册会员。
              </div>
            </div>
            <div class="otder-privacy">登录即代表同意 <span @click="goProtocol('usage.rules.content')">用户协议</span>、<span @click="goProtocol('privacy.policy.content')">隐私政策</span></div>
          </div>
        </div>
      </div>

    </div>
    <Copyright />

  </div>
</template>

<script>
import { login, smsLogin } from '@/api/shop/login'
import { getSysConfig } from '@/api/shop/common'
import { getVerificationCode } from '@/api/shop/verificationCode'
import { getImageCode } from '@/api/shop/signUp'
import { setToken } from '@/utils/auth'
import { mapActions } from 'vuex'
import HeaderTop from '@/components/headerTop'
import Copyright from '@/components/copyright'
export default {
  name: 'Login',
  components: {
    HeaderTop,
    Copyright
  },
  props: [],
  data() {
    return {
      codeUrl: '',
      loginStatus: 'password', // sms
      loginForm: {
        phone: '',
        password: '',
        smsCode: '',
        area_code: 86,
        imageCode: null,
        uuid: null
      },
      verifyCode: {
        show: true,
        count: 0,
        timer: null
      },
      time: 20
    }
  },
  computed: {
  },
  async mounted() {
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
      this.loginStatus = 'password'
      this.loginForm = {
        phone: '',
        password: '',
        smsCode: '',
        area_code: 86,
        imageCode: null,
        uuid: null
      }
      this.verifyCode = {
        show: true,
        count: 0,
        timer: null
      }
      this.time = 20
    },
    loginToggle(e) {
      this.loginForm.smsCode = ''
      this.loginForm.imageCode = ''
      this.loginStatus = e
    },
    async getVerificationCode() {
      this.loadingOpen()
      const response = await getVerificationCode(
        {
          phone: this.loginForm.phone,
          area_code: this.loginForm.area_code,
          type: 0
        }
      )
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
    async getTime() {
      const response = await getSysConfig({ key: 'sms.code.re-obtain.time.interval' })
      this.time = parseInt(response.body.value)
    },
    async getCode() {
      this.loadingOpen()
      const response = await getImageCode()
      this.loadingStop()
      this.codeUrl = `data:image/gif;base64,${response.body.img}`
      this.loginForm.uuid = response.body.uuid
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
    async handleLogin() {
      if (this.loginForm.phone == null || !this.loginForm.phone) {
        this.$notify({
          message: '手机号不能为空',
          type: 'warning'
        })
        return
      }
      if (this.loginStatus === 'sms') {
        if (this.loginForm.smsCode == null || !this.loginForm.smsCode) {
          this.$notify({
            message: '验证码不能为空',
            type: 'warning'
          })
          return
        }
        this.loadingOpen()
        const response = await smsLogin({
          phone: this.loginForm.phone,
          sms_code: this.loginForm.smsCode,
          area_code: this.loginForm.area_code
        })
        this.loadingStop()
        const code = response.head.code
        const message = response.head.message
        if (code === '00') {
          setToken(response.body.token)
          this.$notify({
            message: '登录成功',
            type: 'success'
          })
          if (this.$route.query.returnUrl) {
            this.go(this.$route.query.returnUrl)
          } else {
            this.go('/')
          }
          // window.location.href = getCurrentUrl();
        } else {
          this.$notify({
            message: message,
            type: 'warning'
          })
        }
      } else {
        if (this.loginForm.password == null || !this.loginForm.password) {
          this.$notify({
            message: '密码不能为空',
            type: 'warning'
          })
          return
        }
        if (this.loginForm.imageCode == null || this.loginForm.imageCode.toString().trim() === '') {
          this.$notify({
            message: '图形验证码不能为空',
            type: 'warning'
          })
          return
        }
        this.loadingOpen()
        const responseLogin = await login({
          phone: this.loginForm.phone,
          password: this.loginForm.password,
          image_code: this.loginForm.imageCode,
          uuid: this.loginForm.uuid,
          area_code: this.loginForm.area_code
        })
        this.loadingStop()
        const code = responseLogin.head.code
        const message = responseLogin.head.message
        if (code === '00') {
          setToken(responseLogin.body.token)
          this.$notify({
            message: '登录成功',
            type: 'success'
          })
          if (this.$route.query.returnUrl) {
            this.go(this.$route.query.returnUrl)
          } else {
            this.go('/')
          }
          // window.location.href = getCurrentUrl();
        } else {
          this.$notify({
            message: message,
            type: 'warning'
          })
          if (message === '图形验证码不正确' || message === '图形验证码已过期') {
            this.getCode()
            this.loginForm.imageCode = ''
          }
        }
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
.login::v-deep {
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
  .login_main {
    flex: 1;
    background: url(~@/assets/icons/loginBg.jpg);
    background-size: cover;
    background-repeat: no-repeat;
    background-position: center center;
    background-color: #fff;
    background: #1b1b1e;
    .layout {
      display: flex;
      align-items: center;
      justify-content: flex-end;
      height: 100%;
    }
    .login_form {
      width: 100%;
      max-width: 400px;
      background: #fff;
      border-radius: 15px;
      margin-right: 5%;
      .h1 {
        font-size: 24px;
        padding: 40px 25px 20px;
        border-bottom: 1px solid #ddd;
      }
      .login_form_div {
        padding: 25px;
        padding-bottom: 40px;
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
          cursor: pointer;
          height: 100%;
          width: 100%;
        }
      }
      .el-button {
        width: 100%;
        height: 40px;
        margin-bottom: 10px;
        margin-top: 5px;
      }
      .login_form_other {
        display: flex;
        justify-content: space-between;
        font-size: 14px;
        .span1 {
          color: #f50805;
          cursor: pointer;
        }
      }
    }
  }
  .code,
  .codeing {
    display: inline-block;
    padding: 0px 8px;
    border-radius: 5px;
    background: #ee0a24;
    color: #fff;
    cursor: pointer;
    width: 120px;
    text-align: center;
    height: 33px;
    margin-top: 5px;
    line-height: 33px;
  }
  .codeing {
    background: #aaa;
    cursor: auto;
  }
  .features {
    line-height: 40px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 5px;
  }
  .otder-privacy {
    margin-top: 10px;
    text-align: center;
    span {
      text-decoration: underline;
      cursor: pointer;
    }
  }
  .span2{
    cursor: pointer;
  }
}
</style>
