<template>
  <el-card class="box-card" shadow="never">
    <div slot="header" class="clearfix">
      <span>积分获取规则</span>
    </div>
    <div class="text">
      <el-form :model="integrationObtainConfig"
               ref="configForm"
               :rules="rules"
               label-width="200px">
        <el-form-item label="会员每日登录赠送" prop="loginEveryDay">
          <el-input v-model="integrationObtainConfig.loginEveryDay" class="input-width">
            <template slot="append">积分</template>
          </el-input>
          <span class="note-margin">每天仅第一次登录可获得积分</span>
        </el-form-item>
        <el-form-item label="会员每次发布商品评论赠送" prop="productComment">
          <el-input v-model="integrationObtainConfig.productComment" class="input-width">
            <template slot="append">积分</template>
          </el-input>
        </el-form-item>
        <el-form-item label="会员注册时赠送" prop="memberRegister">
          <el-input v-model="integrationObtainConfig.memberRegister" class="input-width">
            <template slot="append">积分</template>
          </el-input>
        </el-form-item>
        <el-form-item label="每消费" prop="orderChangeIntegration">
          <el-input v-model="integrationObtainConfig.orderChangeIntegration" class="input-width">
            <template slot="append">元</template>
          </el-input>
          <span class="note-margin">可获得1积分，金额不足1积分的部分将自动省去</span>
        </el-form-item>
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

  const integrationType = 0;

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
    name: 'ObtainIntegration',
    data() {
      return {
        integrationObtainConfig: {
          loginEveryDay: '',
          productComment: '',
          memberRegister: '',
          orderChangeIntegration: '',
        },
        rules: {
          loginEveryDay: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ],
          productComment: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ],
          memberRegister: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ],
          orderChangeIntegration: [
            {
              validator: validateIntegrationConfig,
              trigger: 'change'
            }
          ],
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
            this.$confirm('是否确认修改积分获取规则?', '提示', {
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


