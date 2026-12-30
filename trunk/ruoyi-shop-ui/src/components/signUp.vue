<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title=""
      left-text="" left-arrow @click-left="back"
    />
    <div class="wrapper">
      <div class="sign-up-title">用户注册</div>
      <div class="sign-up-form">
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_phone.png"
            alt=""
          ></div>
          <span style="color:red">*</span>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
<!--            <select-->
<!--              v-model="signUpForm.areaCode"-->
<!--            >-->
<!--              <option value="86">+86</option>-->
<!--              <option value="853">+853</option>-->
<!--            </select>-->
            <div class="pickClass">
              <van-field
                readonly
                clickable
                :value="'+'+signUpForm.areaCode"
                @click="showPicker = true"
              />
              <van-popup v-model="showPicker" round position="bottom">
                <van-picker
                  title="区号"
                  show-toolbar
                  :columns="columns"
                  @cancel="showPicker = false"
                  @confirm="onConfirm"
                />
              </van-popup>
            </div>
            <input v-model="signUpForm.phone" class="flexAuto" type="text" placeholder="输入手机号码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_protect.png"
            alt=""
          ></div>
          <span style="color:red">*</span>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.smsCode" class="flexAuto" type="text" placeholder="输入验证码" maxlength="6">
            <span v-show="verifyCode.show" @click="getVerificationCode" class="code">获取验证码</span>
            <span v-show="!verifyCode.show" class="code">{{ verifyCode.count }}</span>
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <span style="color:red">*</span>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.password" class="flexAuto" type="password" placeholder="密码需包含字母和数字，在8~20位之间">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <span style="color:red">*</span>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.confirmPassword" class="flexAuto" type="password" placeholder="确认密码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_user.png"
            alt=""
          ></div>
          <span style="color:red">*</span>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.username" class="flexAuto" type="text" placeholder="您的用户名">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_recommend.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input :disabled="isNomination" v-model="signUpForm.invitationCode" class="flexAuto" type="text" placeholder="推荐码（没推荐人无需填写）">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.takeDeliveryPassword" class="flexAuto" type="password" placeholder="输入6位纯数字提货密码（选填）">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.confirmTakeDeliveryPassword" class="flexAuto" type="password" placeholder="确认提货密码">
          </div>
        </div>
      <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_protect.png"
            alt=""
          ></div>
        <span style="color:red">*</span>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="signUpForm.imageCode" class="flexAuto" type="text" placeholder="输入图形验证码">
            <span class="code-img"><img :src="codeUrl" alt="" @click="getCode"></span>
          </div>
        </div>
        <div class="features flexContainer flexBetween">
          <div style="line-height:24px;color:#333;opacity: 0.5;">
            <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
            提货密码可保障您的货物安全，注册后可在“个人中心 - 设置”页面进行设置。
          </div>
        </div>

      </div>
      <div>
        <van-button @click="signUp" type="danger" block>注册</van-button>
      </div>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import {Dialog, Notify} from 'vant';
  import {getVerificationCode} from "@/api/shop/verificationCode"
  import {signUp,getImageCode} from "@/api/shop/signUp"
  import {login,signUpLogin} from "@/api/shop/login";
  import {setToken} from "@/utils/auth";
  import {getSysConfig} from "@/api/shop/common";
  import Cookies from "js-cookie";

  export default {

    name: 'signUp',

    mixins: [],

    components: {
      [Notify.Component.name]: Notify.Component,
    },

    props: {},

    data() {
      return {
        codeUrl: "",
        signUpForm: {
          phone: null,
          invitationCode: null,
          password: null,
          confirmPassword: null,
          smsCode: null,
          username: null,
          areaCode:86,
          imageCode:null,
          uuid:null,
          takeDeliveryPassword:'',
          confirmTakeDeliveryPassword:''
        },

        verifyCode: {
          show: true,
          count: 0,
          timer: null
        },
        time:20,
        columns:[{text:"+86",value:"86"},{text:"+65",value:"65"},{text:"+853",value:"853"},{text:"+852",value:"852"}],
        showPicker:false,
        isSubmit:false,
        isNomination:false
      }
    },

    computed: {},

    watch: {},

    created() {
      this.getUrlParam();
      this.getTime();
      this.getCode();
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      getCode() {
        getImageCode().then(res => {
          this.codeUrl = "data:image/gif;base64," + res.data.body.img;
          this.signUpForm.uuid = res.data.body.uuid;
          console.log("this.signUpForm.uuid:" + this.signUpForm.uuid);
        });
      },
      getUrlParam(){

        if (Cookies.get('invitationCode')){
          this.isNomination = true;
          this.signUpForm.invitationCode = Cookies.get('invitationCode');
        }

        let distributorCode = this.$route.query.distributorCode;

        if (distributorCode != null){
          this.isNomination = true;
          this.signUpForm.invitationCode = distributorCode;
          Cookies.set('invitationCode',distributorCode,{expires: 1})
        }

      },
      signUp() {
        if(this.isSubmit){
          Notify({type: 'warning', message: '请勿重复注册'});
          return ;
        }
        const that = this;
        const isApprove = this.checkForm();
        if (isApprove) {
          const params = {
            invitation_code: that.signUpForm.invitationCode,
            username: that.signUpForm.username,
            password: that.signUpForm.password,
            phone: that.signUpForm.phone,
            sms_code: that.signUpForm.smsCode,
            area_code: that.signUpForm.areaCode,
            image_code: that.signUpForm.imageCode,
            uuid: that.signUpForm.uuid,
            take_delivery_password: that.signUpForm.takeDeliveryPassword,
          };
          this.isSubmit = true;
          signUp(params).then(response => {
            const code = response.data.head.code;
            const message = response.data.head.message;
            if (code === '00') {
              Notify({type: 'success', message: '注册成功'});
              signUpLogin({
                phone: that.signUpForm.phone,
                password: that.signUpForm.password,
                area_code: that.signUpForm.areaCode
              }).then(response => {
                const code = response.head.code;
                const message = response.head.message;
                if (code === '00') {
                  setToken(response.body.token);
                  Notify({type: 'success', message: '登录成功'});
                  this.$router.push({path: '/index'})
                } else {
                  Notify({type: 'warning', message: message});
                }
              });
              that.$router.push({name: 'login'})
            } else {
              Notify({type: 'warning', message: message});
              this.getCode();
              if (message === '图形验证码不正确' || message === '图形验证码已过期') {
                this.signUpForm.imageCode = '';
              }
            }
            this.isSubmit = false;
          });
        }
      },
      getVerificationCode() {
        getVerificationCode({phone:this.signUpForm.phone,area_code: this.signUpForm.areaCode,type:1}).then(response => {
          const code = response.data.head.code;
          const message = response.data.head.message;
          if (code === '00') {
            Notify({type: 'success', message: '验证码发送成功'});
            this.countDown();
          } else {
            Notify({type: 'warning', message: message});
          }
        });
      },
      /**
       * 倒數
       */
      countDown() {
        const TIME_COUNT = this.time;
        if (!this.verifyCode.timer) {
          this.verifyCode.count = TIME_COUNT;
          this.verifyCode.show = false;
          this.verifyCode.timer = setInterval(() => {
            if (this.verifyCode.count > 0 && this.verifyCode.count <= TIME_COUNT) {
              this.verifyCode.count--;
            } else {
              this.verifyCode.show = true;
              clearInterval(this.verifyCode.timer);
              this.verifyCode.timer = null;
            }
          }, 1000)
        }
      },
      checkForm() {
        let isApprove = false;

        const passwordReg = '^(?![0-9]+$)(?![a-z]+$)(?![A-Z]+$)[0-9A-Za-z]{8,20}$';
        const takePasswordReg = '^[0-9]*$';
        const usernameReg = '/^\\p{Emoji}+$/u';
        const phone = this.signUpForm.phone;
        const smsCode = this.signUpForm.smsCode;
        const password = this.signUpForm.password;
        const confirmPassword = this.signUpForm.confirmPassword;
        const username = this.signUpForm.username;
        const imageCode = this.signUpForm.imageCode;
        const takeDeliveryPassword = this.signUpForm.takeDeliveryPassword;
        const confirmTakeDeliveryPassword = this.signUpForm.confirmTakeDeliveryPassword;
        if (phone === null || phone.trim() === '') {
          Notify({type: 'warning', message: '手机号码不能为空'});
        } else if (takeDeliveryPassword != null && takeDeliveryPassword.trim() !== '' && (takeDeliveryPassword.match(takePasswordReg) == null || takeDeliveryPassword.length != 6)) {
          Notify({type: 'warning', message: '提货密码只能为六位数字'});
        } else if (smsCode === null || smsCode.trim() === '') {
          Notify({type: 'warning', message: '验证码不能为空'});
        } else if (password === null || password.trim() === '') {
          Notify({type: 'warning', message: '密码不能为空'});
        } else if (password.match(passwordReg) == null) {
          Notify({type: 'warning', message: '密码必须包含字母和数字，且在8~20位之间'});
        } else if (confirmPassword === null || confirmPassword.trim() === '') {
          Notify({type: 'warning', message: '确认密码不能为空'});
        } else if (username === null || username.trim() === '' && username.match(usernameReg) == null) {
          Notify({type: 'warning', message: '用户名不能为空'});
        } else if (this.isEmojiCharacter(username)) {
          Notify({type: 'warning', message: '用户名不能输入表情'});
        } else if (username.length > 20) {
          Notify({type: 'warning', message: '用户名最多二十个字符'});
        } else if (password !== confirmPassword) {
          Notify({type: 'warning', message: '确认密码应该与密码相等'});
        } else if (takeDeliveryPassword != null &&takeDeliveryPassword!=''&&confirmTakeDeliveryPassword!=''&& confirmTakeDeliveryPassword !== takeDeliveryPassword) {
          Notify({type: 'warning', message: '确认提货密码应该与提货密码相等'});
        } else if (imageCode === null || imageCode.toString().trim() === '') {
          Notify({type: 'warning', message: '图形验证码不能为空'});
        } else {
          isApprove = true;
        }
        return isApprove;
      },
      back() {
        let query = window.location.href;
        const reg = RegExp(/distributorCode=/);
        if (reg.test(query)){
          this.$router.push('index');
        }else {
          this.$router.back()
        }

      },
      getTime(){
        getSysConfig({key:"sms.code.re-obtain.time.interval"}).then( response => {
          this.time = parseInt(response.body.value);
        })
      },
      onConfirm(value){
        console.log("area_code::::",value)
        this.signUpForm.areaCode = value.value
        this.showPicker = false
      },
      // 效验字符串是否输入emoji表情
      isEmojiCharacter(substring) {
        for (var i = 0; i < substring.length; i++) {
          var hs = substring.charCodeAt(i);
          if (0xd800 <= hs && hs <= 0xdbff) {
            if (substring.length > 1) {
              var ls = substring.charCodeAt(i + 1);
              var uc = ((hs - 0xd800) * 0x400) + (ls - 0xdc00) + 0x10000;
              if (0x1d000 <= uc && uc <= 0x1f77f) {
                return true;
              }
            }
          } else if (substring.length > 1) {
            var ls = substring.charCodeAt(i + 1);
            if (ls == 0x20e3) {
              return true;
            }
          } else {
            if (0x2100 <= hs && hs <= 0x27ff) {
              return true;
            } else if (0x2B05 <= hs && hs <= 0x2b07) {
              return true;
            } else if (0x2934 <= hs && hs <= 0x2935) {
              return true;
            } else if (0x3297 <= hs && hs <= 0x3299) {
              return true;
            } else if (hs == 0xa9 || hs == 0xae || hs == 0x303d || hs == 0x3030
              || hs == 0x2b55 || hs == 0x2b1c || hs == 0x2b1b
              || hs == 0x2b50) {
              return true;
            }
          }
        }
      },
    },
  }
</script>

<!-- Add "scoped" attribute to limit CSS to this component only -->
<style scoped lang="less">
  @import url("~@/mytheme");

  /deep/ .van-hairline--bottom::after {
    border-bottom-width: 0;
  }

  .allContainer {
    min-height: 100vh;
    box-sizing: border-box;
    background: #fff;
    padding-left: 15px;
    padding-right: 15px;
  }

  .header {
    background: #fff;
  }

  /deep/ .van-nav-bar .van-icon {
    color: #000;
  }

  .sign-up-title {
    padding: 20px 0 20px;
    color: #333;
    font-size: 22px;
  }

  .sign-up-list {
    height: 46px;
    border-bottom: 1px solid #ddd;
  }

  .border-botton-none {
    border-bottom: none;
  }

  .sign-up-icon {
    margin-right: 10px;

    img {
      width: 16px;
    }
  }

  .pickClass {
    width: 70px;
  }

  .sign-up-right {
    color: #333;

    select {
      border: none;
      border-right: 1px solid #ddd;
      height: 30px;
      line-height: 30px;
      font-size: 16px;
      padding-right: 5px;
    }

    input {
      border: none;
      height: 30px;
      line-height: 30px;
      padding-left: 5px;
      font-size: 16px;
    }

    .code {
      display: inline-block;
      padding: 2px 8px;
      border-radius: 5px;
      background: #ee0a24;
      color: #fff;
      cursor: pointer;
      width: 80px;
      text-align: center;
    }
  }

  .sign-up-form {
    margin-bottom: 20px;
  }
  .code-img{
    img{
      height: 40px;
    }
  }
  .password_tips{
    color: @red-color;
    margin-top: 2px;
    margin-left: 35px;
  }
</style>

