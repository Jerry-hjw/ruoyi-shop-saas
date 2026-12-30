<template>
  <div class="user">
    <div class="layout">
      <div class="user_left">
        <UserMenu/>
      </div>
      <div class="user_main changePassword">
        <h1 class="h1">修改密码</h1>
        <div class="changePassword_form">
          <el-form ref="form" :model="form" :rules="rules" label-width="120px">
            <el-form-item label="原密码" prop="oldPassword" v-if="memberInfo.password">
              <el-input v-model="form.oldPassword" show-password placeholder="请输入原密码"></el-input>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" show-password placeholder="请输入新密码"></el-input>
            </el-form-item>
            <el-form-item label="确认新密码" prop="reNewPassword">
              <el-input v-model="form.reNewPassword" show-password placeholder="再次输入新密码"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="onSubmit('form')">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getImgUrl,getShopType } from "@/api/api"
import {changePassword} from "@/api/shop/forget"
import { mapState, mapActions, store } from "vuex";
import {getMemberInfo} from "@/api/shop/personal"
import UserMenu from "@/components/userMenu";

export default {
  name: 'userchangePassword',
  props: [],
  components: {
    UserMenu
  },
  computed: {
  },
  data() {
    var validatePass = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请输入密码'));
      } else {
        if (this.form.newPassword !== '') {
          this.$refs.form.validateField('reNewPassword');
        }
        callback();
      }
    };
    var validatePass2 = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入新密码'));
      } else if (value !== this.form.newPassword) {
        callback(new Error('两次输入密码不一致'));
      } else {
        callback();
      }
    };
    return {
      form: {
        oldPassword: null,
        newPassword: null,
        reNewPassword: null,
      },
      rules:{
        oldPassword: [
          { required: true, message: '请输入旧密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true,validator: validatePass, trigger: 'blur' }
        ],
        reNewPassword: [
          { required: true,validator: validatePass2,  trigger: 'blur' }
        ],
      },
      memberInfo:{},
    }
  },
  async mounted() {
    this.init()
  },
  methods: {
    ...mapActions([
      "loadingOpen",
      "loadingStop",
      "loadingHide",
    ]),
    back () {
      this.$router.back()
    },
    go(page) {
      this.$router.push(page);
    },
    async init(){
      this.getMemberInfo()
    },
    async getMemberInfo(){
      const params = {
      };
      this.loadingOpen();
      var response = await getMemberInfo(params)
      this.loadingStop();
      if (response.head.code == '00') {
        this.memberInfo = response.body;
      }
    },
    async onSubmit(formName){
      var that = this
      this.$refs[formName].validate(async (valid) => {
        if (valid) {
          const params = {
            old_password: that.form.oldPassword,
            new_password: that.form.newPassword,
          };
          this.loadingOpen();
          var response = await changePassword(params)
          this.loadingStop();
          if (response.head.code === '00') {
            this.$notify({
              message: '修改成功',
              type: 'success'
            });
            this.go('/user/order')
            // that.$router.push({ path: '/index' })
          } else {
            this.$notify({
              message: response.head.message,
              type: 'success'
            });
          }
        } else {
          return false;
        }
      });
    }
  },
  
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

}
</style>
