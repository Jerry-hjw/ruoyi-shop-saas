<template>
  <el-form ref="form" :model="user" :rules="rules" label-width="80px">
    <el-form-item :label="$t('tablecol.system_user_userNickname')" prop="nickName">
      <el-input v-model="user.nickName" />
    </el-form-item>
    <el-form-item :label="$t('tablecol.system_user_phoneNumber')" prop="phonenumber">
      <el-input v-model="user.phonenumber" maxlength="11" />
    </el-form-item>
    <el-form-item :label="$t('tablecol.system_user_email')" prop="email">
      <el-input v-model="user.email" maxlength="50" />
    </el-form-item>
    <el-form-item :label="$t('tablecol.system_user_sex')" v-if="isOpenSex">
      <el-radio-group v-model="user.sex">
        <el-radio label="0">{{$t('tablecol.system_user_man')}}</el-radio>
        <el-radio label="1">{{$t('tablecol.system_user_woman')}}</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item>
      <el-button type="primary" size="mini" @click="submit">{{$t('tablecol.common_sure')}}</el-button>
      <el-button type="danger" size="mini" @click="close">{{$t('tablecol.common_cancel')}}</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
import { updateUserProfile } from "@/api/system/user";

export default {
  props: {
    user: {
      type: Object
    }
  },
  data() {
    return {

      //是否开启性别选项
      isOpenSex: false,

      // 表单校验
      rules: {
        nickName: [
          { required: true, message: this.$t('tablecol.system_user_userNickNameNoEmpty'), trigger: "blur" }
        ],
        email: [
          // { required: true, message: "郵箱地址不能為空", trigger: "blur" },
          {
            type: "email",
            message: this.$t('tablecol.system_user_correctEmail'),
            trigger: ["blur", "change"]
          }
        ],
        phonenumber: [
          // { required: true, message: "手機號碼不能為空", trigger: "blur" },
          {
            pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
            message: this.$t('tablecol.system_user_correctPhoneNumber'),
            trigger: "blur"
          }
        ]
      }
    };
  },

  created() {
    this.getConfigKey("sys.user.isOpenSex").then(response => {
      this.isOpenSex = response.msg === 'true';
    });
  },
  methods: {
    submit() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          updateUserProfile(this.user).then(response => {
            this.msgSuccess(this.$t('tablecol.common_editSuc'));
          });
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
