<!--
*@财务邮箱
*@author genlin.Li
*@date 2023/3/13 17:55
-->
<template>
  <el-card class="form-container" shadow="never">
    <el-form :model="emailSetting"
             ref="emailSettingForm"
             :rules="rules"
             label-width="auto">
      <el-form-item label="采购计划财务通知邮箱" prop="financeEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.financeEmail" class="input-width">
        </el-input>
      </el-form-item>
      <el-form-item>
        <el-button
          @click="confirm('emailSettingForm')"
          type="primary">提交
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>


<script>


import {getEmailSetting, updateEmailSetting} from "@/api/erp/financeEmail";

export default {
  name: "financeEmail",
  props: {},
  components: {},
  data() {
    return {
      emailSetting: {
        financeEmail: null
      },
      rules: {
        financeEmail: [{
          required: true,
          message: "不能为空",
          trigger: 'blur'
        }],
      },
    }
  },
  created() {
    this.getList()
  },
  methods: {

    getList() {
      getEmailSetting().then(res=>{
        console.log('res',res)
        this.emailSetting = res.data
      })
    },
    confirm(formName) {
      this.$refs[formName].validate((valid) => {
        const data ={
          'financeEmail':this.emailSetting.financeEmail
        }
        console.log('data',data)
        if (valid) {
          this.$confirm('是否要提交修改?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {

            updateEmailSetting(data).then(response => {
              this.$message({
                type: 'success',
                message: '提交成功!',
                duration: 1000
              });
              this.getDetail();
            })
          });
        } else {
          this.$message({
            message: '请正确填写信息',
            type: 'warning'
          });
          return false;
        }
      });
    },


  },
}
</script>

<style scoped>
.input-width {
  width: 80%;
}
.form-container {
  margin-left: 20%;
  margin-top: 2%;
  width: 60%;
}
</style>
