<template> 
  <el-card class="form-container" shadow="always">
    <el-form :model="rateSetting"
             ref="rateSettingForm"
             :rules="rules"
             label-width="190px">
      <el-form-item label="保税仓关税税率：" prop="bondedTariffRate">
        <el-input v-model.trim="rateSetting.bondedTariffRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">关税=会员价*关税税率 *关税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="保税仓关税税率折扣：" prop="bondedTariffRateDiscount">
        <el-input v-model.trim="rateSetting.bondedTariffRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="保税仓增值税税率：" prop="bondedVatRate">
        <el-input v-model.trim="rateSetting.bondedVatRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">增值税=（会员价+关税）*增值税税率*增值税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="保税仓增值税税率折扣：" prop="bondedVatRateDiscount">
        <el-input v-model.trim="rateSetting.bondedVatRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="保税仓消费税税率：" prop="bondedConsumptionRate">
        <el-input v-model.trim="rateSetting.bondedConsumptionRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">消费税=（会员价+关税+增值税）*消费税税率*消费税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="保税仓消费税税率折扣：" prop="bondedConsumptionRateDiscount">
        <el-input v-model.trim="rateSetting.bondedConsumptionRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="国内仓关税税率：" prop="domesticTariffRate">
        <el-input v-model.trim="rateSetting.domesticTariffRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">关税=会员价*关税税率 *关税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="国内仓关税税率折扣：" prop="domesticTariffRateDiscount">
        <el-input v-model.trim="rateSetting.domesticTariffRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="国内仓增值税税率：" prop="domesticVatRate">
        <el-input v-model.trim="rateSetting.domesticVatRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">增值税=（会员价+关税）*增值税税率*增值税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="国内仓增值税税率折扣：" prop="domesticVatRateDiscount">
        <el-input v-model.trim="rateSetting.domesticVatRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="国内仓消费税税率：" prop="domesticConsumptionRate">
        <el-input v-model.trim="rateSetting.domesticConsumptionRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">消费税=（会员价+关税+增值税）*消费税税率*消费税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="国内仓消费税税率折扣：" prop="domesticConsumptionRateDiscount">
        <el-input v-model.trim="rateSetting.domesticConsumptionRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="海外仓关税税率：" prop="overseasTariffRate">
        <el-input v-model.trim="rateSetting.overseasTariffRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">关税=会员价*关税税率 *关税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="海外仓关税税率折扣：" prop="overseasTariffRateDiscount">
        <el-input v-model.trim="rateSetting.overseasTariffRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="海外仓增值税税率：" prop="overseasVatRate">
        <el-input v-model.trim="rateSetting.overseasVatRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">增值税=（会员价+关税）*增值税税率*增值税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="海外仓增值税税率折扣：" prop="overseasVatRateDiscount">
        <el-input v-model.trim="rateSetting.overseasVatRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item label="海外仓消费税税率：" prop="overseasConsumptionRate">
        <el-input v-model.trim="rateSetting.overseasConsumptionRate" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">消费税=（会员价+关税+增值税）*消费税税率*消费税税率折扣</strong></span>
      </el-form-item>
      <el-form-item label="海外仓消费税税率折扣：" prop="overseasConsumptionRateDiscount">
        <el-input v-model.trim="rateSetting.overseasConsumptionRateDiscount" class="input-width"/>
        <span style="margin-left: 15px"><strong class="note-margin">*如果没有折扣，则设置1</strong></span>
      </el-form-item>
      <el-form-item>
        <el-button
          @click="confirm('rateSettingForm')"
          type="primary">提交</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>
<script>
  import {getRateSetting,updateRateSetting,addRateSetting} from '@/api/shop/rateSetting';
  // const defaultOrderSetting = {
  //   id: null,
  //   flashOrderOvertime: 0,
  //   normalOrderOvertime: 0,
  //   confirmOvertime: 0,
  //   finishOvertime: 0,
  //   commentOvertime: 0
  // };
  // const checkTime = (rule, value, callback) => {
  //   if (!value) {
  //     return callback(new Error('时间不能为空'));
  //   }
  //   console.log("checkTime",value);
  //   let intValue = parseInt(value);
  //   if (!Number.isInteger(intValue)) {
  //     return callback(new Error('请输入数字值'));
  //   }
  //   callback();
  // };
  export default {
    name: 'RateSetting',
    data() {
      return {
        rateSetting: {},
        queryParams: {
          rateTemplateId:0,
        },

        rules: {
          bondedTariffRate: [
            { required: true, message: '保税仓关税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10}
          ],
          bondedTariffRateDiscount: [
            { required: true, message: '保税仓关税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10}
          ],
          bondedVatRate: [
            { required: true, message: '保税仓增值税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          bondedVatRateDiscount: [
            { required: true, message: '保税仓增值税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          bondedConsumptionRate: [
            { required: true, message: '保税仓消费税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          bondedConsumptionRateDiscount: [
            { required: true, message: '保税仓消费税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          domesticTariffRate: [
            { required: true, message: '国内仓关税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          domesticTariffRateDiscount: [
            { required: true, message: '国内仓关税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          domesticVatRate: [
            { required: true, message: '国内仓增值税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          domesticVatRateDiscount: [
            { required: true, message: '国内仓增值税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          domesticConsumptionRate: [
            { required: true, message: '国内仓消费税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          domesticConsumptionRateDiscount: [
            { required: true, message: '国内仓消费税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
          ],
          overseasTariffRate: [
          { required: true, message: '海外仓关税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
        ],
          overseasTariffRateDiscount: [
          { required: true, message: '海外仓关税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
        ],
          overseasVatRate: [
          { required: true, message: '海外仓增值税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
        ],
          overseasVatRateDiscount: [
          { required: true, message: '海外仓增值税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
        ],
          overseasConsumptionRate: [
          { required: true, message: '海外仓消费税税率不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
        ],
          overseasConsumptionRateDiscount: [
          { required: true, message: '海外仓消费税税率折扣不能为空或必须为数字或不能超过10位数字', trigger: 'blur',pattern:'^(?!0{2,})(?:\\d{1,4}(\\.\\d+)?|10{4})$', max: 10 }
        ]
      }
    }
  },
    beforeRouteLeave(to, from, next) {
      if (to.name === 'RateTemplate') {
        to.meta.isUseCache = true;
      }
      next();
    },
    created(){
      this.getDetail();
    },
    methods:{
      confirm(formName){
        if (this.$route.params.id){
          this.rateSetting.rateTemplateId = this.$route.params.id
        }
        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$confirm('是否要提交修改?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              if (this.rateSetting.id){
                updateRateSetting(this.rateSetting).then(response=>{
                  this.$message({
                    type: 'success',
                    message: '修改成功!',
                    duration:1000
                  });
                  // this.getDetail();
                  this.$router.go(-1);
                })
              }else {
                addRateSetting(this.rateSetting).then(response=>{
                  this.$message({
                    type: 'success',
                    message: '添加成功!',
                    duration:1000
                  });
                  // this.getDetail();
                  this.$router.go(-1);
                })
              }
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
      getDetail(){
        if (this.$route.params.id){
          this.queryParams.rateTemplateId = this.$route.params.id;
        }
        getRateSetting(this.queryParams).then(response=>{
          if (response.data){
            this.rateSetting=response.data;
          }
        })
      }
    }
  }
</script>
<style scoped>
  .input-width {
    width: 20%;
  }

  .note-margin {
    /*background: #E1F2F9;*/
    height: 27px;
    line-height: 27px;
    padding-left: 5px;
    padding-right: 5px;
    margin-top: 1px;
    color: #666;
    font-size: 10px;
  }
  .form-container{
    margin-left: 20%;
    margin-top: 2%;
    width: 60%;
  }
  .el-form{
    margin-left: 10%;
  }
</style>


