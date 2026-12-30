<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title=""
      left-text="" left-arrow @click-left="back"
    />
    <div class="wrapper">
      <div class="sign-up-title"><template v-if="type == 1">设置</template><template v-else>修改</template>提货密码</div>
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
<!--              v-model="updateForm.area_code"-->
<!--            >-->
<!--              <option value="86">+86</option>-->
<!--              <option value="853">+853</option>-->
<!--            </select>-->
            <div class="pickClass">
              <van-field
                readonly
                clickable
                :value="'+'+updateForm.area_code"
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
            <input v-model="updateForm.phone" class="flexAuto" type="text" placeholder="输入手机号码" disabled>
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_protect.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="updateForm.smsCode" class="flexAuto" type="text" placeholder="输入验证码" maxlength="6" style="width:150px">
            <span v-show="verifyCode.show" @click="getVerificationCode" class="code">获取验证码</span>
            <span v-show="!verifyCode.show" class="code">{{ verifyCode.count }}</span>
          </div>
        </div>
<!--        <div class="sign-up-list flexContainer flexCenter"  v-if="memberObj.take_delivery_password != null && memberObj.take_delivery_password != ''">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="updateForm.oldPassword" class="flexAuto" type="password" placeholder="输入旧密码">
          </div>
        </div>-->
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="updateForm.password" class="flexAuto" type="password" placeholder="请输入6位数字的密码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="updateForm.confirmPassword" class="flexAuto" type="password" placeholder="请输入6位数字的密码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter" v-if="type == 1 && is_take_password_by_delivery_hide == 'true'">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <van-field
              label="申请提货是否需要输入提货密码："
              :value=getText(is_take_password_by_delivery)
              placeholder="请选择"
              @click="typeE1"
              class="pickUpPassword"
              readonly
            />
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter" v-if="type == 1">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <van-field
              label="查看提货码是否需要输入提货密码："
              :value=getText(is_take_password_by_qrcode)
              placeholder="请选择"
              @click="typeE2"
              class="pickUpPassword"
              readonly
            />
          </div>
        </div>
        <div class="features flexContainer flexBetween" v-if="type == 1">
          <div style="line-height:24px;color:#333;opacity: 0.5;">
            <van-icon name="warning-o" size="18" color="red" style="vertical-align: -15%"/>
            为了您的货物安全，请设置提货密码。
          </div>
        </div>

      </div>
      <div>
        <van-button @click="forget" type="danger" block>确定</van-button>
      </div>
      <van-popup
        v-model="show1"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns1"
          @cancel="show1 = false"
          @confirm="onConfirm1"
        />
      </van-popup>

      <van-popup
        v-model="show2"
        round
        position="bottom"
      >
        <van-picker
          show-toolbar
          :columns="columns2"
          @cancel="show2 = false"
          @confirm="onConfirm2"
        />
      </van-popup>
    </div>
  </div>
</template>

<script>
  import {getCurrency} from "@/api/api";
  import {updateTakeDeliveryPassword} from "@/api/shop/forget"
  import {getMemberInfo} from "@/api/shop/personal"
  import {getVerificationCode} from "@/api/shop/verificationCode"
  import {Notify} from "vant";
  import {getSysConfig} from "@/api/shop/common";

  export default {

    name: 'UpdateTakeDeliveryPassword',

    mixins: [],

    components: {},

    props: {},

    data() {
      return {
        updateForm: {
          phone: null,
          password: null,
          confirmPassword: null,
          smsCode: null,
          area_code:86,
          oldPassword:null
        },
        verifyCode: {
          show: true,
          count: 0,
          timer: null
        },
        columns:[{text:"+86",value:"86"},{text:"+65",value:"65"},{text:"+853",value:"853"},{text:"+852",value:"852"}],
        showPicker:false,
        memberObj:{},
        type:null,
        show1: false,
        show2: false,
        is_take_password_by_qrcode:null,
        is_take_password_by_delivery:null,
        columns1:[{text:'否',value:0},{text:'是',value:1}],
        columns2:[{text:'否',value:0},{text:'是',value:1}],
        is_take_password_by_delivery_hide:null,
      }
    },

    computed: {},

    watch: {},

    created() {
      this.type = this.$route.query.type;
      this.initMember();
      this.getDeliveryHide("is.take.password.by.delivery.enable");
    },

    mounted() {
    },

    destroyed() {
    },

    methods: {
     getCurrencyType(){
        return getCurrency();
      },
      initMember(){
        getMemberInfo().then(response => {
          this.memberObj=response.data.body;
          this.updateForm.phone=this.memberObj.phone;
          this.is_take_password_by_delivery=this.memberObj.is_take_password_by_delivery
          this.is_take_password_by_qrcode=this.memberObj.is_take_password_by_qrcode
        });
      },
      getDeliveryHide(value){
        getSysConfig({key:value}).then( response => {
          this.is_take_password_by_delivery_hide=response.body.value
        })
      },
      onConfirm1(value, index) {
        this.is_take_password_by_delivery = value.value;
        this.show1 = false
      },
      onConfirm2(value, index) {
        this.is_take_password_by_qrcode = value.value;
        this.show2 = false
      },
      getText(value){
        if(value == null){
          return value
        }else if(value === 0){
          return "否"
        }else{
          return "是"
        }
      },
      typeE1() {
        this.show1 = true
      },
      typeE2() {
        this.show2 = true
      },
      forget() {
        const that = this;
        const isApprove = this.checkForm();
        if (isApprove) {
          const params = {
            password: that.updateForm.password,
            phone: that.updateForm.phone,
            sms_code: that.updateForm.smsCode,
            area_code: that.updateForm.area_code,
            old_password: that.updateForm.oldPassword,
            is_take_password_by_delivery: that.is_take_password_by_delivery,
            is_take_password_by_qrcode: that.is_take_password_by_qrcode,
          };
          updateTakeDeliveryPassword(params).then(response => {
            const code = response.data.head.code;
            const message = response.data.head.message;
            if (code === '00') {
              Notify({type: 'success', message: '修改成功'});
              var type = this.$route.query.type;
              if(type == 1){
                this.$router.back();
              }else{
                that.$router.push({ path: '/index' })
              }
            } else {
              Notify({type: 'warning', message: message});
            }
          });
        }
      },
      getVerificationCode() {
        if(!this.updateForm.phone || this.updateForm.phone == null){
          Notify({type: 'warning', message: '请输入手机号码'});
          return ;
        }
        getVerificationCode({phone:this.updateForm.phone,area_code: this.updateForm.area_code,type:2}).then(response => {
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
        const TIME_COUNT = 60;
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
        const takePasswordReg = '^[0-9]*$';
        const phone = this.updateForm.phone;
        const smsCode = this.updateForm.smsCode;
        const password = this.updateForm.password;
        const confirmPassword = this.updateForm.confirmPassword;

        if (phone === null || phone.trim() === '') {
          Notify({type: 'warning', message: '手机号码不能为空'});
        } else if (smsCode === null || smsCode.trim() === '') {
          Notify({type: 'warning', message: '验证码不能为空'});
        } else if (password === null || password.trim() === '') {
          Notify({type: 'warning', message: '新密码不能为空'});
        } else if (password.match(takePasswordReg) == null || password.length != 6) {
          Notify({type: 'warning', message: '提货密码只能为六位数字'});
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
        if(this.type==1){
          this.$router.go(-3);
        }else{
          this.$router.back();
        }
      },
      onConfirm(value){
        console.log("area_code::::",value)
        this.updateForm.area_code = value.value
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
    .pickUpPassword{
      padding:0px;
      font-size:16px;
      color:#666;
      display: flex;
      /deep/ .van-cell__title{
        width: 265px;
        margin-left: 5px;
        margin-right: 0px;
      }
    }
  }

  .sign-up-form {
    margin-bottom: 20px;
  }
  @media screen and (max-width: 369px) {
    .sign-up-right {
      .pickUpPassword{
        font-size: 14px;
        /deep/ .van-cell__title{
          width: 230px;
        }
      }
      select{
        font-size: 14px;
      }
      input{
        font-size: 14px;
      }
    }
  }
</style>

