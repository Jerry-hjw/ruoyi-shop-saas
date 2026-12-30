<template>
  <div style="margin-top: 50px">
    <el-form :model="value" :rules="rules" ref="stockInInfoForm" label-width="80px" style="width: 600px" size="small">
      <el-form-item label="仓库" prop="warehouseId">
        <el-select v-model="queryParams.warehouseId" placeholder="请选择仓库">
            <el-option
              v-for="(value, key) in warehouseIdOptions"
              :key="key"
              :label="value"
              :value="parseInt(key)"
            ></el-option>
          </el-select>
      </el-form-item>
      <el-form-item label="进仓类型" prop="inType">
        <el-select v-model="queryParams.inType" placeholder="请选择进仓类型" clearable size="small">
          <el-option
            v-for="dict in inTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="进仓时间" prop="inTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.inTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择进仓时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="操作人" prop="creator">
        <el-input
          v-model="queryParams.creator"
          placeholder="请输入操作人"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="审核时间" prop="approveTime">
        <el-date-picker clearable size="small" style="width: 200px"
          v-model="queryParams.approveTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择审核时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="审核人" prop="approver">
        <el-input
          v-model="queryParams.approver"
          placeholder="请输入审核人"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="拒绝理由" prop="rejectReason">
        <el-input
          v-model="queryParams.rejectReason"
          placeholder="请输入拒绝理由"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="进仓送货单号" prop="deliveryInBillNumber">
        <el-input
          v-model="queryParams.deliveryInBillNumber"
          placeholder="请输入进仓送货单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      
    <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
            type="primary"
            icon="el-icon-plus"
            size="mini"
            @click="handleAdd"
          >新增</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
            type="danger"
            icon="el-icon-delete"
            size="mini"
            :disabled="multiple"
            @click="handleDelete"
          >删除</el-button>
        </el-col>
	      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="stockInDetailList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="进仓明细ID" align="center" prop="stockIn" v-if="false"/>
      <el-table-column label="仓库ID" align="center" prop="warehouseId" :formatter="warehouseIdFormat" />
      <el-table-column label="进仓类型" align="center" prop="inType" :formatter="inTypeFormat" />
      <el-table-column label="进仓时间" align="center" prop="inTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.inTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="creator" :formatter="creatorFormat" />
      <el-table-column label="审核时间" align="center" prop="approveTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审核人" align="center" prop="approver" :formatter="approverFormat" />
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" />
      <el-table-column label="拒绝理由" align="center" prop="rejectReason" :formatter="rejectReasonFormat" />
      <el-table-column label="附言" align="center" prop="remark" :formatter="remarkFormat" />
      <el-table-column label="进仓送货单号" align="center" prop="deliveryInBillNumber" :formatter="deliveryInBillNumberFormat" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:in:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:in:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    </el-form>
  </div>
</template>

<script>

  export default {
    name: "StockInDetail",
    props: {
      value: Object,
      isEdit: {
        type: Boolean,
        default: false
      }
    },
    data() {
      return {
        
        hasEditCreated:false,
        isShow:true,
        rules: {
         // subTitle: [{required: true, message: '请输入商品副标题', trigger: 'blur'}],
        }
      };
    },
    created() {


    },
    computed:{
     
    },
    watch: {

    },
    methods: {
      //处理编辑逻辑
      handleEditCreated(){

      }
    }
  }
</script>

<style scoped>
  .form-container {
    width: 800px;
  }
</style>
