<template>
  <el-card class="form-container" shadow="never">
    <el-form :model="emailSetting"
             ref="emailSettingForm"
             :rules="rules"
             label-width="auto">
      <el-form-item label="国内仓银行汇款凭证通知邮箱" prop="domesticBankEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.domesticBankEmail" class="input-width">
        </el-input>
      </el-form-item>
      <el-form-item label="海外仓银行汇款/支票/现金凭证通知邮箱" prop="overseasBankEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.overseasBankEmail" class="input-width">
        </el-input>
      </el-form-item>
      <el-form-item label="分销商申请通知邮箱" prop="distributorEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.distributorEmail" class="input-width">
        </el-input>
      </el-form-item>
      <el-form-item label="分销商提现申请通知邮箱" prop="distributorEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.distributorWithdrawEmail" class="input-width">
        </el-input>
      </el-form-item>
      <el-form-item label="订单退款申请通知邮箱" prop="refundEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.refundEmail" class="input-width">
        </el-input>
      </el-form-item>
      <el-form-item label="支付完成发货通知邮箱" prop="paymentCompletedDeliveryNoticeEmail">
        <el-input type="textarea" :rows="6" v-model="emailSetting.paymentCompletedDeliveryNoticeEmail" class="input-width">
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
import {getEmailSetting, updateEmailSetting} from '@/api/shop/emailSetting';

export default {
  name: 'emailSetting',
  data() {
    return {
      emailSetting: {
        domesticBankEmail: null,
        overseasBankEmail: null,
        distributorEmail: null,
        refundEmail: null,
        distributorWithdrawEmail: null,
        paymentCompletedDeliveryNoticeEmail: null
      },
      rules: {
        domesticBankEmail: [{
          required: true,
          message: "不能为空",
          trigger: 'change'
        }],
        overseasBankEmail: [{
          required: true,
          message: "不能为空",
          trigger: 'change'
        }],
        distributorEmail: [{
          required: true,
          message: "不能为空",
          trigger: 'change'
        }],
        refundEmail: [{
          required: true,
          message: "不能为空",
          trigger: 'change'
        }],
        distributorWithdrawEmail: [{
          required: true,
          message: "不能为空",
          trigger: 'change'
        }],
        paymentCompletedDeliveryNoticeEmail:  [{
          required: true,
          message: "不能为空",
          trigger: 'change'
        }],
      }
    }
  },
  created() {
    this.getDetail();
  },
  methods: {
    confirm(formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          this.$confirm('是否要提交修改?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            updateEmailSetting(this.emailSetting).then(response => {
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
    getDetail() {
      getEmailSetting().then(response => {
        this.emailSetting = response.data;
        console.log("emailSetting:" + JSON.stringify(this.emailSetting));
      })
    }
  }
}
</script>
<style scoped>
.input-width {
  width: 80%;
}

.note-margin {
  margin-left: 15px;
}

.form-container {
  margin-left: 20%;
  margin-top: 2%;
  width: 60%;
}

.el-form {
  margin-left: 10%;
}
</style>


