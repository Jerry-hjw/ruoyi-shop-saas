<template>
  <el-card class="form-container" shadow="never">
    <el-form :model="orderSetting"
             ref="orderSettingForm"
             :rules="rules"
             label-width="auto">
<!--      <el-form-item label="秒杀订单超过" prop="seckill">
        <el-input v-model="orderSetting.seckill" class="input-width">
          <template slot="append">分</template>
        </el-input>
        <span class="note-margin">未付款，订单自动关闭</span>
      </el-form-item>-->
      <el-form-item label="订单超过" prop="normal">
        <el-input v-model="orderSetting.normal" class="input-width">
          <template slot="append">分</template>
        </el-input>
        <span class="note-margin">未付款，订单自动关闭</span>
      </el-form-item>
      <el-form-item label="银行汇款/支票/现金订单超过" prop="normal">
        <el-input v-model="orderSetting.bankOrderMaxTime" class="input-width">
          <template slot="append">小时</template>
        </el-input>
        <span class="note-margin">未付款，订单自动关闭</span>
      </el-form-item>
      <el-form-item label="自提订单二维码" prop="normal">
        <el-input v-model="orderSetting.selfQrcodeMaxTime" class="input-width">
          <template slot="append">小时</template>
        </el-input>
        <span class="note-margin">失效</span>
      </el-form-item>

      <el-form-item label="自提订单" prop="selfOrderTake">
        <el-input v-model="orderSetting.selfOrderTake" class="input-width">
          <template slot="append">小时</template>
        </el-input>
        <span class="note-margin">后才能提货</span>
      </el-form-item>

      <el-form-item label="自提订单提前" prop="selfOrderOut">
        <el-input v-model="orderSetting.selfOrderOut" class="input-width">
          <template slot="append">小时</template>
        </el-input>
        <span class="note-margin">通知仓库出仓</span>
      </el-form-item>

      <el-form-item label="自提订单提货时间超过" prop="selfOrderInvalid">
        <el-input v-model="orderSetting.selfOrderInvalid" class="input-width">
          <template slot="append">小时</template>
        </el-input>
        <span class="note-margin">失效</span>
      </el-form-item>

      <!--el-form-item label="发货超过" prop="delivery">
        <el-input v-model="orderSetting.delivery" class="input-width">
          <template slot="append">天</template>
        </el-input>
        <span class="note-margin">发货自动完成(无效)</span>
      </el-form-item-->



      <el-form-item label="国内仓确认收货" prop="complete">
        <el-input v-model="orderSetting.complete" class="input-width">
          <template slot="append">天</template>
        </el-input>
        <span class="note-margin">内可以进行退款</span>
      </el-form-item>
      <el-form-item label="海外仓付款成功" prop="overseasComplete">
        <el-input v-model="orderSetting.overseasComplete" class="input-width">
          <template slot="append">天</template>
        </el-input>
        <span class="note-margin">内可以进行退款</span>
      </el-form-item>
      <el-form-item label="退款商品需" prop="refundMaxBack">
        <el-input v-model="orderSetting.refundMaxBack" class="input-width">
          <template slot="append">天</template>
        </el-input>
        <span class="note-margin">内可寄回</span>
      </el-form-item>
      <el-form-item label="购物车不能超过" prop="shopping">
        <el-input v-model="orderSetting.shopping" class="input-width">
          <template slot="append">件</template>
        </el-input>
      </el-form-item>
      <el-form-item label="国内仓订单金额超过" prop="domesticAuthOrderAmount">
        <el-input v-model="orderSetting.domesticAuthOrderAmount" class="input-width">
          <template slot="append">{{ getShopCurrencyName() }}</template>
        </el-input>
        <span class="note-margin">需要先进行实名认证才能下单</span>
      </el-form-item>
      <el-form-item label="海外仓订单金额超过" prop="overseasAuthOrderAmount">
        <el-input v-model="orderSetting.overseasAuthOrderAmount" class="input-width">
          <template slot="append">{{ getShopCurrencyName() }}</template>
        </el-input>
        <span class="note-margin">需要先进行实名认证才能下单</span>
      </el-form-item>
      <el-form-item label="订单金额超过" prop="bankTransferLimitAmount">
        <el-input v-model="orderSetting.bankTransferLimitAmount" class="input-width">
          <template slot="append">{{ getShopCurrencyName() }}</template>
        </el-input>
        <span class="note-margin">才能选择银行汇款</span>
      </el-form-item>
      <el-form-item label="保税仓单笔最大交易金额" prop="bondedMaxAmount">
        <el-input class="input-width" v-model="orderSetting.bondedMaxAmount">
          <template slot="append">{{ getShopCurrencyName() }}</template>
        </el-input>
      </el-form-item>
      <el-form-item label="国内仓单笔最大交易金额" prop="domesticMaxAmount">
        <el-input class="input-width" v-model="orderSetting.domesticMaxAmount">
          <template slot="append">{{ getShopCurrencyName() }}</template>
        </el-input>
      </el-form-item>
      <el-form-item label="海外仓单笔最大交易金额" prop="overseasMaxAmount">
        <el-input class="input-width" v-model="orderSetting.overseasMaxAmount">
          <template slot="append">{{ getShopCurrencyName() }}</template>
        </el-input>
      </el-form-item>
      <el-form-item label="分销商分成比例最大为" prop="overseasMaxAmount">
        <el-input-number controls-position="right"  :max=100 class="input-width" v-model="orderSetting.distributorProfitMax" />
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item label="二级分销商分成比例" prop="secondDistributorProfitPercent">
        <el-input-number controls-position="right"  :max=100 class="input-width" v-model="orderSetting.secondDistributorProfitPercent" />
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item label="分销商默认分成比例" prop="distributorDefaultProfitPercent">
        <el-input-number controls-position="right"  :max=100 class="input-width" v-model="orderSetting.distributorDefaultProfitPercent" />
        <span class="note-margin">%</span>
      </el-form-item>
      <el-form-item>
        <el-button
          @click="confirm('orderSettingForm')"
          type="primary">提交
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>
<script>
  import {getOrderSetting, updateOrderSetting} from '@/api/shop/orderSetting';

  const validateOrderConfig = (rule, value, callback) => {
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
        } else if (Number(value) > 99999999) {
          callback(new Error('不能超过 99,999,999'));
        }else {
          callback();
        }
      }
    }, 0);
  };

  const validateSelfOrderInvalidConfig = (rule, value, callback) => {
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
        } else if (Number(value) > 24) {
          callback(new Error('不能超过 24小时'));
        } else if(Number(value) < 0) {
          callback(new Error('不能小于 0小时'));
        } else {
          callback();
        }
      }
    }, 0);
  };
  export default {
    name: 'OrderSetting',
    data() {
      const validateSelfOrderConfig = (rule, value, callback) => {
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
            } else if (Number(value) > 24) {
              callback(new Error('不能超过 24小时'));
            } else if(Number(value) < 0) {
              callback(new Error('不能小于 0小时'));
            } else if (this.orderSetting.selfOrderTake && this.orderSetting.selfOrderOut && Number(this.orderSetting.selfOrderTake) < Number(this.orderSetting.selfOrderOut)){
                callback(new Error('等待提货时间不能小于提前通知仓库出仓时间'));
            } else {
              callback();
            }
          }
        }, 0);
      };
      const validateAmountOrderConfig = (rule, value, callback) => {
        if (!value) {
          return callback(new Error('不能为空'));
        }
        setTimeout(() => {
          if (!Number(value)) {
            callback(new Error('最多输入2位小数'));
          } else {
            const re = /^((0{1}\.\d{1,2})|([1-9]\d*\.{1}\d{1,2})|([1-9]+\d*))$/;
            const rsCheck = re.test(value);
            if (!rsCheck) {
              callback(new Error('最多输入2位小数'));
            } else if (Number(value) > 99999999) {
              callback(new Error('不能超过 99,999,999'));
            }else {
              callback();
            }
          }
        }, 0);
      };
      return {
        orderSetting: {
          domesticAuthOrderAmount: null,
          overseasAuthOrderAmount: null,
          bankTransferLimitAmount: null,
          bondedMaxAmount: null,
          domesticMaxAmount: null,
          overseasMaxAmount: null,
          refundMaxBack: null,
          selfOrderTake: null,
          selfOrderOut: null,
          selfOrderInvalid: null,
          distributorDefaultProfitPercent:null
        },
        rules: {
          selfOrderTake: [
            {
              required: true,
              validator: validateSelfOrderConfig,
              trigger: 'change'
            }
          ],
          selfOrderOut: [
            {
              required: true,
              validator: validateSelfOrderConfig,
              trigger: 'change'
            }
          ],
          selfOrderInvalid: [
            {
              required: true,
              validator: validateSelfOrderInvalidConfig,
              trigger: 'change'
            }
          ],
          domesticAuthOrderAmount: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          overseasAuthOrderAmount: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          bankTransferLimitAmount: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          seckill: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          normal: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          delivery: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          refundPeriod: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          complete: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          overseasComplete: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          shopping: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          bondedMaxAmount: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          domesticMaxAmount: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          overseasMaxAmount: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          refundMaxBack: [
            {
              required: true,
              validator: validateOrderConfig,
              trigger: 'change'
            }
          ],
          secondDistributorProfitPercent: [
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            }
          ],
          distributorDefaultProfitPercent:[
            {
              required: true,
              validator: validateAmountOrderConfig,
              trigger: 'change'
            },
            {
              validator: (rule, value, callback) => {
                if(value > this.orderSetting.distributorProfitMax) {
                  callback(new Error('不能大于分销商分成最大比例'))
                }else{
                  callback()
                }
              },
              trigger: 'change'
            }
          ],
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
              updateOrderSetting(this.orderSetting).then(response => {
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
      getDetail() {
        getOrderSetting().then(response => {
          this.orderSetting = response.data;
          console.log("orderSetting:" + JSON.stringify(this.orderSetting));
        })
      },
      getShopCurrencyName() {
        if (process.env.VUE_APP_PLATFORM_TYPE !== 'CN') {
          return process.env.VUE_APP_BASE_CURRENCY;
        } else {
          return "元"
        }
      }
    }
  }
</script>
<style scoped>
  .input-width {
    width: 50%;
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


