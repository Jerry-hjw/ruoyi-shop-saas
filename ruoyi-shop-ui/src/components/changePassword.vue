<template>
  <div class="allContainer">
    <van-nav-bar
      class="header"
      title=""
      left-text="" left-arrow @click-left="back"
    />
    <div class="wrapper">
      <div class="sign-up-title">修改密码</div>
      <div class="sign-up-form">
        <div class="sign-up-list flexContainer flexCenter" v-if="memberInfo.password">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="passwordForm.oldPassword" class="flexAuto" type="password" placeholder="输入旧密码" >
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="passwordForm.password" class="flexAuto" type="password" placeholder="输入新密码">
          </div>
        </div>
        <div class="sign-up-list flexContainer flexCenter">
          <div class="sign-up-icon"><img
            src="../assets/icon/icon_password.png"
            alt=""
          ></div>
          <div class="flexAuto sign-up-right flexContainer flexCenter">
            <input v-model="passwordForm.confirmPassword" class="flexAuto" type="password" placeholder="确认新密码">
          </div>
        </div>

      </div>
      <div>
        <van-button @click="submitForm" type="danger" block>确定</van-button>
      </div>
    </div>
  </div>
</template>

<script>
import {changePassword} from "@/api/shop/forget"
import {getVerificationCode} from "@/api/shop/verificationCode"
import {Notify} from "vant";
import {getMemberInfo} from "@/api/shop/personal"
import {getCurrency} from "@/api/api"


export default {

  name: 'changePassword',

  mixins: [],

  components: {},

  props: {},

  data() {
    return {
      memberInfo:{},
      passwordForm: {
        oldPassword: null,
        password: null,
        confirmPassword: null,
      },
      verifyCode: {
        show: true,
        count: 0,
        timer: null
      }
    }
  },

  computed: {},

  watch: {},

  created() {
    getMemberInfo().then(response => {
      this.memberInfo = response.data.body;
    })
  },

  mounted() {
  },

  destroyed() {
  },

  methods: {
     getCurrencyType(){
        return getCurrency();
      },
    submitForm() {
      const that = this;
      const isApprove = this.checkForm();
      if (isApprove) {
        const params = {
          old_password: that.passwordForm.oldPassword,
          new_password: that.passwordForm.password,
        };
        changePassword(params).then(response => {
          const code = response.data.head.code;
          const message = response.data.head.message;
          if (code === '00') {
            Notify({type: 'success', message: '修改成功'});
            that.$router.push({ path: '/index' })
          } else {
            Notify({type: 'warning', message: message});
          }
        });
      }
    },
    checkForm() {
      let isApprove = false;
      const oldPassword = this.passwordForm.oldPassword;
      const password = this.passwordForm.password;
      const confirmPassword = this.passwordForm.confirmPassword;
      if (this.memberInfo.password && (oldPassword === null || oldPassword.trim() === '')) {
        Notify({type: 'warning', message: '旧密码不能为空'});
      } else if (password === null || password.trim() === '') {
        Notify({type: 'warning', message: '新密码不能为空'});
      } else if (confirmPassword === null || confirmPassword.trim() === '') {
        Notify({type: 'warning', message: '确认新密码不能为空'});
      }else if (!(this.passwordForm.password === this.passwordForm.confirmPassword)) {
        Notify({type: 'warning', message: '两次密码输入不相同，请重新输入'});
      }else {
        isApprove = true;
      }
      return isApprove;
    },
    back() {
      this.$router.back()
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
    background: #f1f1f1;
    cursor: pointer;
    width: 80px;
    text-align: center;
  }
}

.sign-up-form {
  margin-bottom: 20px;
}
</style>

