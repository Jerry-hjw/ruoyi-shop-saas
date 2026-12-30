<template>
  <div class="allContainer">

    <div class="header">
      <div style="float: left">
        <van-nav-bar  title="" left-text="" left-arrow @click-left="back" >
        </van-nav-bar>
      </div>

      <div style="float: right;line-height: 30px;margin-right: 10px" class="van-icon">
        <!-- <div @click="go('/signUp')">注册</div> -->
      </div>
    </div>




    <div class="wrapper">
      <div class="sign-up-logo"><img
        src="../assets/icon/logo.png"
        alt=""
      ></div>
      <div class="sign-up-title"></div>

      <div class="sign-up-form">
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_phone.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
<!--            <select-->
<!--              name=""-->
<!--              id=""-->
<!--              v-model="loginForm.area_code"-->
<!--            >-->
<!--              <option value="86">+86</option>-->
<!--              <option value="853">+853</option>-->
<!--            </select>-->
            <div class="pickClass">
              <van-field
                readonly
                clickable
                :value="'+'+loginForm.area_code"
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

            <input
              class="flexAuto"
              type="text"
              placeholder="输入手机号码"
              v-model="loginForm.phone"
            >
          </div>
        </div>
        <div v-if="loginStatus === 'sms'">
          <div class="sign-up-list flexContainer flexCenter">
            <div class="sign-up-icon"><img
              src="../assets/icon/icon_protect.png"
              alt=""
            ></div>
            <div class="flexAuto sign-up-right flexContainer flexCenter">
              <input
                class="flexAuto"
                type="text"
                placeholder="输入验证码"
                maxlength="6"
                v-model="loginForm.smsCode"
              >
              <span v-show="verifyCode.show" @click="getVerificationCode" class="code">获取验证码</span>
              <span v-show="!verifyCode.show" class="code">{{ verifyCode.count }}</span>
            </div>
          </div>
          <div class="features">
            <div @click="loginToggle('password')"><b>密码登录</b></div>
<!--            <div @click="go('/signUp')">注册</div>-->
            <div @click="go('/forget')">忘记密码?</div>
          </div>
        </div>
        <div v-else>
          <div class="sign-up-list flexContainer flexCenter">
            <div class="sign-up-icon"><img
              src="../assets/icon/icon_password.png"
              alt=""
            ></div>
            <div class="flexAuto sign-up-right flexContainer flexCenter">
              <input
                class="flexAuto"
                type="password"
                placeholder="输入密码"
                v-model="loginForm.password"
              >
            </div>
          </div>
          <div class="sign-up-list flexContainer flexCenter">
            <div class="sign-up-icon"><img
              src="../assets/icon/icon_protect.png"
              alt=""
            ></div>
            <div class="flexAuto sign-up-right flexContainer flexCenter">
              <input v-model="loginForm.imageCode" class="flexAuto" type="text" placeholder="输入图形验证码">
              <span class="code-img"><img :src="codeUrl" alt="" @click="getCode"></span>
            </div>
          </div>
<!--          <div class="sign-up-list flexContainer flexCenter">
            <div class="sign-up-icon"><img
              src="../assets/icon/icon_protect.png"
              alt=""
            ></div>
            <div class="flexAuto sign-up-right flexContainer flexCenter">
              <input
                class="flexAuto"
                type="text"
                placeholder="输入验证码"
                v-model="loginForm.smsCode"
              >
              <span class="code-img"><img src="../assets/img11.jpg" alt=""></span>
            </div>
          </div>-->
          <div class="features flexContainer flexBetween">
            <div @click="loginToggle('sms')"><b>短信验证登录</b></div>
            <div @click="go('/forget')">忘记密码?</div>
          </div>
          <div class="features flexContainer flexBetween">
            <div style="line-height:24px;color:#333;opacity: 0.5;">
              <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
              旧系统会员有绑定手机号码的，请通过短信验证登录并修改密码。如旧系统没有绑定手机号码的，请重新注册会员。
            </div>
          </div>
<!--          <div class="features flexContainer flexBetween">-->
<!--            <div style="line-height:24px;color:#333;opacity: 0.5;">-->
<!--              <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>-->
<!--              由于目前海外商城与国内商城已拆分，两个商城之间的会员不通用。如您尚未在本商城注册，请先注册再登录。-->
<!--            </div>-->
<!--          </div>-->
        </div>
      </div>

      <div>
        <van-button
          type="danger"
          block
          @click="handleLogin"
        >登录
        </van-button>
        <van-button
          type="default"
          @click="go('/signUp')"
          block
          class="register_btn"
        >注册
        </van-button>
      </div>

      <br>

      <div class="flexContainer flexCenter">
        <b @click="go('index')">返回首页</b>
      </div>

      <br>

    </div>
    <div class="other">
      <div v-show="false">
        <div class="other-title">其他社交账号快速登录</div>
        <div class="other-img">
          <img src="../assets/icon/icon_qq.png" alt="">
          <img src="../assets/icon/icon_wechat.png"
               alt="">
        </div>
      </div>
      <div class="otder-privacy">登录即代表同意 <span @click="goProtocol('usage.rules.content')">用户协议</span>、<span @click="goProtocol('privacy.policy.content')">隐私政策</span></div>
    </div>
  </div>
</template>

<script>
import {getCurrency} from "@/api/api";
import {login,smsLogin, getInfo} from "@/api/shop/login"
import {getSysConfig} from "@/api/shop/common";
import {Dialog, Notify} from 'vant';
import {getVerificationCode} from "@/api/shop/verificationCode"
import {setToken,getCurrentUrl} from '@/utils/auth'
import {getImageCode} from "@/api/shop/signUp"
import { mapState, mapActions, store } from "vuex";
  export default {

    name: 'login',

    mixins: [],

    components: {},

    props: {},

    data() {
      return {
        codeUrl: "",
        loginStatus: 'password' ,// sms
        loginForm:{
          phone:'',
          password:'',
          smsCode:'',
          area_code:86,
          imageCode:null,
          uuid: null,
        },
        verifyCode: {
          show: true,
          count: 0,
          timer: null
        },
        time:20,
        columns:[{text:"+86",value:"86"},{text:"+65",value:"65"},{text:"+853",value:"853"},{text:"+852",value:"852"}],
        showPicker:false
      }
    },

    computed: {},

    watch: {},

    created() {
      this.getTime();
      this.getCode();
    },

    mounted() {
      console.log(this.$route.query.returnUrl)
    },

    destroyed() {
    },

    methods: {
      ...mapActions([
        "loadingOpen", // 打开
        "loadingStop", // 关闭
        "loadingHide" // 直接关闭
      ]),
     getCurrencyType(){
        return getCurrency();
      },
      getCode() {
        getImageCode().then(res => {
          this.codeUrl = "data:image/gif;base64," + res.data.body.img;
          this.loginForm.uuid = res.data.body.uuid;
        });
      },
      getVerificationCode() {
        getVerificationCode({phone:this.loginForm.phone,area_code: this.loginForm.area_code,type:0}).then(response => {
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
      handleLogin() {
        if(this.loginForm.phone == null || !this.loginForm.phone){
          Notify({type: 'warning', message: '手机号不能为空'});
          return ;
        }
        if(this.loginStatus === "sms"){
          if(this.loginForm.smsCode == null || !this.loginForm.smsCode){
            Notify({type: 'warning', message: '验证码不能为空'});
            return ;
          }
          // this.loadingOpen();
          smsLogin({phone: this.loginForm.phone,sms_code: this.loginForm.smsCode,area_code: this.loginForm.area_code}).then(response => {
            // this.loadingStop();
            const code = response.head.code;
            const message = response.head.message;
            if (code === '00') {
              setToken(response.body.token);
              Notify({type: 'success', message: '登录成功'});
              if(this.$route.query.returnUrl){
                this.go(this.$route.query.returnUrl)
              }else{
                this.go('/')
              }
              // window.location.href = getCurrentUrl();
            } else {
              Notify({type: 'warning', message: message});
            }
          });
        }else{
          if(this.loginForm.password == null || !this.loginForm.password){
            Notify({type: 'warning', message: '密码不能为空'});
            return ;
          }
          if (this.loginForm.imageCode == null || this.loginForm.imageCode.toString().trim() == ''){
            Notify({type: 'warning', message: '图形验证码不能为空'});
            return ;
          }
          login({phone: this.loginForm.phone,password: this.loginForm.password,image_code: this.loginForm.imageCode,uuid:this.loginForm.uuid,area_code: this.loginForm.area_code}).then(response => {
            const code = response.head.code;
            const message = response.head.message;
            if (code === '00') {
              setToken(response.body.token);
              Notify({type: 'success', message: '登录成功'});
              if(this.$route.query.returnUrl){
                this.go(this.$route.query.returnUrl)
              }else{
                this.go('/')
              }
              // window.location.href = getCurrentUrl();
            } else {
              Notify({type: 'warning', message: message});
              this.getCode();
              if (message === '图形验证码不正确' || message === '图形验证码已过期') {
                this.loginForm.imageCode = '';
              }
            }
          });
        }
      },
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
      back() {
        if(history.length<=2){
          this.go('/')
        }else{
          window.history.go(-1)
        }
        
      },
      loginToggle(e) {
        this.loginStatus = e
      },
      go(index) {
        this.$router.push(index)
      },
      signUp: function (index) {
        this.$router.push('signUp')
      },
      goProtocol(obj) {
        this.$router.push({ name: 'protocol', query: {contentType : obj}})
      },
      getTime(){
        getSysConfig({key:"sms.code.re-obtain.time.interval"}).then( response => {
          this.time = parseInt(response.body.value);
        })
      },
      onConfirm(value){
        console.log("area_code::::",value)
        this.loginForm.area_code = value.value
        this.showPicker = false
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

  .allContainer {
    min-height: 100vh;
    box-sizing: border-box;
    background: #fff;
    padding-left: 15px;
    padding-right: 15px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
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
      width: 50%;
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

  .sign-up-logo {
    text-align: center;
    padding-top: 20px;

    & img {
      width: 180px;
    }
  }

  .features {
    line-height: 40px;
    display: flex;
    justify-content: space-between;
    align-items: center;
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
  .code-img{
    img{
      height: 40px;
    }
  }
  .register_btn{
    margin-top:10px;
    background: #ff8917;
    color: #fff;
  }
</style>

