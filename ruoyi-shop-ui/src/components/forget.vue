<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title=""
      left-text="" left-arrow @click-left="back"
    />
    <div class="wrapper">
      <div class="sign-up-title">忘记密码</div>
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
<!--              v-model="forgetForm.area_code"-->
<!--            >-->
<!--              <option value="86">+86</option>-->
<!--              <option value="853">+853</option>-->
<!--            </select>-->
            <div class="pickClass">
              <van-field
                readonly
                clickable
                :value="'+'+forgetForm.area_code"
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
            <input v-model="forgetForm.phone" class="flexAuto" type="text" placeholder="输入手机号码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_protect.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="forgetForm.smsCode" class="flexAuto" type="text" placeholder="输入验证码" maxlength="6">
            <span v-show="verifyCode.show" @click="getVerificationCode" class="code">获取验证码</span>
            <span v-show="!verifyCode.show" class="code">{{ verifyCode.count }}</span>
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="forgetForm.password" class="flexAuto" type="password" placeholder="输入新密码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="forgetForm.confirmPassword" class="flexAuto" type="password" placeholder="确认新密码">
          </div>
        </div>

      </div>
      <div>
        <van-button @click="forget" type="danger" block>确定</van-button>
      </div>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api"
  import {forget} from "@/api/shop/forget"
  import {getVerificationCode} from "@/api/shop/verificationCode"
  import {Notify} from "vant";

  export default {

    name: 'forget',

    mixins: [],

    components: {},

    props: {},

    data() {
      return {
        forgetForm: {
          phone: null,
          password: null,
          confirmPassword: null,
          smsCode: null,
          area_code:86
        },
        verifyCode: {
          show: true,
          count: 0,
          timer: null
        },
        columns:[{text:"+86",value:"86"},{text:"+65",value:"65"},{text:"+853",value:"853"},{text:"+852",value:"852"}],
        showPicker:false
      }
    },

    computed: {},

    watch: {},

    created() {
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      forget() {
        const that = this;
        const isApprove = this.checkForm();
        if (isApprove) {
          const params = {
            password: that.forgetForm.password,
            phone: that.forgetForm.phone,
            sms_code: that.forgetForm.smsCode,
            area_code: that.forgetForm.area_code,
          };
          forget(params).then(response => {
            const code = response.data.head.code;
            const message = response.data.head.message;
            if (code === '00') {
              Notify({type: 'success', message: '修改成功'});
              that.$router.push({name: 'login'})
            } else {
              Notify({type: 'warning', message: message});
            }
          });
        }
      },
      getVerificationCode() {
        if(!this.forgetForm.phone || this.forgetForm.phone == null){
          Notify({type: 'warning', message: '请输入手机号码'});
          return ;
        }
        getVerificationCode({phone:this.forgetForm.phone,area_code: this.forgetForm.area_code,type:2}).then(response => {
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
      countDown() {
        const TIME_COUNT = 20;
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

        const phone = this.forgetForm.phone;
        const smsCode = this.forgetForm.smsCode;
        const password = this.forgetForm.password;
        const confirmPassword = this.forgetForm.confirmPassword;

        if (phone === null || phone.trim() === '') {
          Notify({type: 'warning', message: '手机号码不能为空'});
        } else if (smsCode === null || smsCode.trim() === '') {
          Notify({type: 'warning', message: '验证码不能为空'});
        } else if (password === null || password.trim() === '') {
          Notify({type: 'warning', message: '新密码不能为空'});
        } else if (confirmPassword === null || confirmPassword.trim() === '') {
          Notify({type: 'warning', message: '确认新密码不能为空'});
        } else if (password !== confirmPassword) {
          Notify({type: 'warning', message: '确认密码应该与新密码相等'});
        } else {
          isApprove = true;
        }
        return isApprove;
      },
      back() {
        this.$router.back()
      },
      onConfirm(value){
        console.log("area_code::::",value)
        this.forgetForm.area_code = value.value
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
</style>

