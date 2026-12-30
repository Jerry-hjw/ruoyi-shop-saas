<template>
  <el-form ref="form" :model="user" :rules="rules" label-width="80px">
    <el-form-item :label="$t('tablecol.system_user_oldPassword')" prop="oldPassword">
      <el-input v-model="user.oldPassword" :placeholder="$t('tablecol.system_user_oldPasswordTips')" type="password" />
    </el-form-item>
    <el-form-item :label="$t('tablecol.system_user_newPassword')" prop="newPassword">
      <el-input v-model="user.newPassword" :placeholder="$t('tablecol.system_user_newPasswordTips')" type="password" />
    </el-form-item>
    <el-form-item :label="$t('tablecol.system_user_isPassword')" prop="confirmPassword">
      <el-input v-model="user.confirmPassword" :placeholder="$t('tablecol.system_user_isPasswordTips')" type="password" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" size="mini" @click="submit">{{$t('tablecol.common_sure')}}</el-button>
      <el-button type="danger" size="mini" @click="close">{{$t('tablecol.common_cancel')}}</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
import { updateUserPwd } from "@/api/system/user";

export default {
  data() {
    const equalToPassword = (rule, value, callback) => {
      if (this.user.newPassword !== value) {
        callback(new Error(this.$t('tablecol.system_user_isSamePasswordError')));
      } else {
        callback();
      }
    };
    return {
      test: "1test",
      user: {
        oldPassword: undefined,
        newPassword: undefined,
        confirmPassword: undefined
      },
      // 表单校验
      rules: {
        oldPassword: [
          { required: true, message: this.$t('tablecol.system_user_oldPasswordNoEmpty'), trigger: "blur" }
        ],
        newPassword: [
          { required: true, message: this.$t('tablecol.system_user_userPasswordNoEmpty'), trigger: "blur" },
          { min: 8, max: 16, message: this.$t('tablecol.system_user_userPasswordLength'), trigger: "blur" },
          { pattern: '^(?![0-9]+$)(?![a-z]+$)(?![A-Z]+$)[0-9A-Za-z]{8,16}$', message: this.$t('tablecol.system_user_userPasswordFormatError'), trigger: "blur" }
        ],
        confirmPassword: [
          { required: true, message: this.$t('tablecol.system_user_isPasswordNoEmpty'), trigger: "blur" },
          { required: true, validator: equalToPassword, trigger: "blur" }
        ]
      }
    };
  },
  methods: {
    submit() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          updateUserPwd(this.user.oldPassword, this.user.newPassword).then(
            response => {
              if (response.code === 200) {
                this.msgSuccess("修改成功");
              }
            }
          );
        }
      });
    },
    close() {
      this.$store.dispatch("tagsView/delView", this.$route);
      this.$router.push({ path: "/index" });
    }
  }
};
</script>
