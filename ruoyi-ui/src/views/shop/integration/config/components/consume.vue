<template>
  <el-card class="box-card" shadow="never">
    <div slot="header" class="clearfix">
      <span>积分兑换规则</span>
    </div>
    <div class="text item">
      <el-form :model="integrationObtainConfig"
               ref="configForm"
               :rules="rules"
               label-width="200px">
        <el-form-item label="每一元需要抵扣" prop="deductionPerAmount">
          <el-input v-model="integrationObtainConfig.deductionPerAmount" class="input-width">
            <template slot="append">积分</template>
          </el-input>
        </el-form-item>
        <el-form-item label="最多可抵订单金额的" prop="maxPercentPerOrder">
          <el-input v-model="integrationObtainConfig.maxPercentPerOrder" class="input-width">
            <template slot="append">%</template>
          </el-input>
          <span class="note-margin"></span>
        </el-form-item>
        <el-form-item label="每次最少兑换" prop="useUnit">
          <el-input v-model="integrationObtainConfig.useUnit" class="input-width">
            <template slot="append">积分</template>
          </el-input>
          <span class="note-margin"></span>
        </el-form-item>
<!--        <el-form-item label="是否与优惠券同用" prop="couponStatus">-->
<!--          <el-radio v-model="integrationObtainConfig.couponStatus" label="1">是</el-radio>-->
<!--          <el-radio v-model="integrationObtainConfig.couponStatus" label="0">否</el-radio>-->
<!--        </el-form-item>-->
      </el-form>
      <el-row :gutter="20">
        <el-col :span="20" :offset="20">
          <el-button
            @click="confirm('configForm')"
            type="primary">提交
          </el-button>
        </el-col>
      </el-row>
    </div>
  </el-card>
</template>
<script>
  import {getIntegrationConfig, updateIntegrationConfig} from '@/api/shop/integration';

  const integrationType = 1;

  const validateIntegrationConfig = (rule, value, callback) => {
    if (!value) {
      return callback(new Error('不能为空'));
    }
    setTimeout(() => {
      if (!Number(value)) {
        callback(new Error('只能输入正整数'));
      } else {
        const re = /^[0-9]*[1-9][0-9]*$/;
        const rsCheck = re.test(value);
        if (!rsCheck) {
          callback(new Error('只能输入正整数'));
        } else if (Number(value) > 999999990) {
          callback(new Error('不能超过 1,000,000,000'));
        } else {
          callback();
        }
      }
    }, 0);
  };

  export default {
    name: 'ConsumeIntegration',
    data() {
      return {
        integrationObtainConfig: {
          deductionPerAmount: '',
          maxPercentPerOrder: '',
          useUnit: '',
          couponStatus: '',
        },
        rules: {
          deductionPerAmount: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ],
          maxPercentPerOrder: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ],
          useUnit: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ]
        }
      }
    },
    created() {
      this.getConfig();
    },
    methods: {
      confirm(formName) {
        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$confirm('是否确认修改积分兑换规则?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              updateIntegrationConfig(this.integrationObtainConfig, integrationType).then(response => {
                this.$message({
                  type: 'success',
                  message: '提交成功!',
                  duration: 1000
                });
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
      getConfig() {
        getIntegrationConfig(integrationType).then(response => {
          this.integrationObtainConfig = response.data;
        })
      }
    }
  }
</script>

<style scoped>
  .input-width {
    width: 40%;
  }

  .note-margin {
    margin-left: 2%;
  }

  .box-card {
    margin-left: 20%;
    margin-top: 2%;
    width: 60%;
  }

  .el-form {
    margin-left: 10%;
  }
</style>


