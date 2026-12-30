<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true"  label-width="auto">
      <el-form-item label="采购单编号" prop="id">
        <el-input
          v-model="queryParams.id"
          placeholder="请输入采购单编号"
          @blur="cleanValue(queryParams.id)"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

  </div>
</template>

<script>
import {updatePurchaseOrderById} from "@/api/erp/purchaseOrder";

export default {
  name: "updatePurchaseOrder",
  props: {},
  components: {},
  data() {
    return {
      queryParams:{
        id:null
      }
    }
  },
  created() {
  },
  methods: {



    /** 搜索按钮操作 */
    handleQuery() {
      updatePurchaseOrderById(this.queryParams.id, 0).then(res=>{
        this.msgSuccess(res.msg)
      })
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
    },
    cleanValue(value) {
      this.queryParams.id = value.replace(/[^\d]/g, '')
      return value.replace(/[^\d]/g, '')
    },
  },
}
</script>

<style scoped>

</style>
