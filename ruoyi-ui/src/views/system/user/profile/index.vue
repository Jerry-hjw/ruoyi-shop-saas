<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col :span="6" :xs="24">
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>{{$t('tablecol.system_user_personal')}}</span>
          </div>
          <div>
<!--            <div class="text-center">-->
<!--              <userAvatar :user="user" />-->
<!--            </div>-->
            <ul class="list-group list-group-striped">
              <li class="list-group-item">
                <svg-icon icon-class="user" />{{$t('tablecol.system_loginLog_userName')}}
                <div class="pull-right">{{ user.userName }}</div>
              </li>
              <li class="list-group-item">
                <svg-icon icon-class="phone" />{{$t('tablecol.system_user_phoneNumber')}}
                <div class="pull-right">{{ user.phonenumber }}</div>
              </li>
              <li class="list-group-item">
                <svg-icon icon-class="email" />{{$t('tablecol.system_user_email')}}
                <div class="pull-right">{{ user.email }}</div>
              </li>
<!--              <li class="list-group-item">-->
<!--                <svg-icon icon-class="tree" />所属部门-->
<!--                <div class="pull-right" v-if="user.dept">{{ user.dept.deptName }} / {{ postGroup }}</div>-->
<!--              </li>-->
              <li class="list-group-item">
                <svg-icon icon-class="peoples" />{{$t('tablecol.system_user_role')}}
                <div class="pull-right">{{ roleGroup }}</div>
              </li>
              <li class="list-group-item">
                <svg-icon icon-class="date" />{{$t('tablecol.common_createTime')}}
                <div class="pull-right">{{ user.createTime }}</div>
              </li>
            </ul>
          </div>
        </el-card>
      </el-col>
      <el-col :span="18" :xs="24">
        <el-card>
          <div slot="header" class="clearfix">
            <span>{{$t('tablecol.system_user_basic')}}</span>
          </div>
          <el-tabs v-model="activeTab">
            <el-tab-pane :label="$t('tablecol.system_user_basic')" name="userinfo">
              <userInfo :user="user" />
            </el-tab-pane>
            <el-tab-pane v-if="isOpenSystemUserPassword" :label="$t('tablecol.system_user_change_password')" name="resetPwd">
              <resetPwd :user="user" />
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import userAvatar from "./userAvatar";
import userInfo from "./userInfo";
import resetPwd from "./resetPwd";
import {getOpenSystemUserPassword, getUserProfile} from "@/api/system/user";

export default {
  name: "Profile",
  components: { userAvatar, userInfo, resetPwd },
  data() {
    return {
      user: {},
      roleGroup: {},
      postGroup: {},
      activeTab: "userinfo",
      //是否开启使用系统用户密码
      isOpenSystemUserPassword: undefined
    };
  },
  created() {
    this.getOpenSystemUserPassword();
    this.getUser();
  },
  methods: {
    getOpenSystemUserPassword(){
      getOpenSystemUserPassword().then(response => {
          this.isOpenSystemUserPassword = response.msg;
        }
      );
    },
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data;
        this.roleGroup = response.roleGroup;
        this.postGroup = response.postGroup;
      });
    }
  }
};
</script>
