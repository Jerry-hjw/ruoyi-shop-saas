<template>
    <el-card class="form-container" shadow="never">
    <el-form ref="elForm" :model="formData" :rules="rules" size="medium" label-width="100px">
      <el-row>
        <el-form-item label="报表类型" prop="reportType">
          <el-select v-model="formData.reportType" placeholder="请选择报表类型" clearable :style="{width: '80%'}">
            <el-option
              v-for="(item, index) in reportTypeOptions"
              :key="item.key"
              :label="item.value"
              :value="parseInt(item.key)"
              :disabled="item.disabled">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围" prop="timeLimitRage">
          <el-date-picker type="daterange" v-model="formData.timeLimitRage" format="yyyy-MM-dd"
                          value-format="yyyy-MM-dd" :style="{width: '80%'}" start-placeholder="开始日期" end-placeholder="结束日期"
                          range-separator="至" clearable></el-date-picker>
        </el-form-item>
      </el-row>
      <el-form-item size="large">
        <el-button type="primary" @click="submitForm" v-preventReClick>导出</el-button>
        <el-button @click="resetForm">重置</el-button>
      </el-form-item>
    </el-form>
    </el-card>
</template>
<script>
import { getReportTypeList,exportReport } from "@/api/shop/report";

export default {
  components: {},
  props: [],
  data() {
    return {
      formData: {
        reportType: null,
        timeLimitRage: [],
      },
      rules: {
        reportType: [{
          required: true,
          message: '请选择报表类型',
          trigger: 'change'
        }],
        timeLimitRage: [{
          required: true,
          message: '时间范围不能为空',
          trigger: 'change'
        }],
      },
      reportTypeOptions: [],
    }
  },
  computed: {},
  watch: {},
  created() {
    this.getReportType();
  },
  mounted() {},
  methods: {
    getCurrencys(){
      return process.env.VUE_APP_BASE_CURRENCY;
    },
    getReportType() {
      getReportTypeList().then(response => {
        let reportList = response.data;
        let optionObj = null;
        let optionArr = [];
        if (reportList.length > 0) {
          for (let i = 0; i < reportList.length; i++) {
              if(this.getCurrencys().trim()=='CNY' && reportList[i].configName.indexOf('到店支付日结报表')>-1) {
                continue;
              }
              optionObj = {};
              optionObj.key = reportList[i].configValue;
              optionObj.value = reportList[i].configName;
              optionArr.push(optionObj)
          }
        }
        this.reportTypeOptions = optionArr
      })
    },
    submitForm() {
      this.$refs['elForm'].validate(valid => {
        if (valid) {
          exportReport(this.addDateRange(this.formData, this.formData.timeLimitRage)).then(response => {
            console.log(response);
            this.download(response.msg);
          })
        }
      })
    },
    resetForm() {
      this.$refs['elForm'].resetFields()
    },
    addDateRange(params, timeLimitRage) {
      let search = params
      search.timeLimitBeginTime = null
      search.timeLimitEndTime = null

      if (timeLimitRage != null && timeLimitRage.length > 0) {
        search.timeLimitBeginTime = timeLimitRage[0]
        search.timeLimitEndTime = timeLimitRage[1]
      }
      return search
    },
  }
}

</script>
<style scoped>
.form-container {
  margin-left: 20%;
  margin-top: 2%;
  width: 60%;
}
</style>
