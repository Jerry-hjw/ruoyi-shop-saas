<template>
  <el-card class="form-container" shadow="never">
    <el-form ref="elForm" :model="formData" :rules="rules" size="medium" label-width="100px">
      <el-row :gutter="15">
        <el-col :span="12">
          <el-form-item label="总打印状态" prop="status">
            <el-input v-model="formData.status" :disabled='true' clearable :style="{width: '100%'}"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="" v-if="status === 0">
            <el-button type="primary" icon="el-icon-printer" size="medium" @click="resumePrinting()"> 恢复打印</el-button>
          </el-form-item>
        </el-col>
        <el-col :span="24">
        <el-form-item label="暂停原因" prop="reason">
          <el-input v-model="formData.reason" type="textarea" :disabled='true'
                    :autosize="{minRows: 4, maxRows: 4}" :style="{width: '100%'}"></el-input>
        </el-form-item>
        </el-col>
      </el-row>
    </el-form>
  </el-card>
</template>
<script>
import {listPrint, updatePrint} from "@/api/monitor/print"

export default {
  components: {},
  props: [],
  data() {
    return {
      status: null,
      formData: {
        status: '',
        reason: '',
      },
      rules: {},
    }
  },
  computed: {},
  watch: {},
  created() {
    this.getList();
  },
  mounted() {
  },
  methods: {
    getList() {
      listPrint().then(response => {
        if (response.data.status === 0) {
          this.formData.reason = response.data.reason;
        }
        this.formData.status = response.data.status === 1 ? "开启" : "暂停";
        this.status = response.data.status;
      })
    },
    resumePrinting() {
      updatePrint().then(response => {
        if (response.code === 200) {
          this.msgSuccess("恢复成功");
          this.formData.reason = '';
          this.getList();
        }
      })
    },
    submitForm() {
      this.$refs['elForm'].validate(valid => {
        if (!valid) return
        // TODO 提交表单
      })
    },
    resetForm() {
      this.$refs['elForm'].resetFields()
    },
  },
  resumePrinting() {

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
