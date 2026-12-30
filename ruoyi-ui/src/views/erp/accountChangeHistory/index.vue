<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="账户名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入账号名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="账号类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="请选择账号类型" clearable size="small">
          <el-option
            v-for="dict in typeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="流水编号" prop="serialNo">
        <el-input
          v-model="queryParams.serialNo"
          placeholder="请输入流水编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="子账户类型" prop="subAccountType" label-width="90px">
        <el-select v-model="queryParams.subAccountType" placeholder="请选择子账户类型" clearable size="small">
          <el-option
            v-for="dict in subAccountTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="项目" prop="project">
        <el-select v-model="queryParams.project" placeholder="请选择项目" clearable size="small">
          <el-option
            v-for="dict in projectOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="原始单据类型" prop="originalOrderType" label-width="100px">
        <el-select v-model="queryParams.originalOrderType" placeholder="请选择原始单据类型" clearable size="small">
          <el-option
            v-for="dict in originalOrderTypeOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="原始单编号" prop="originalNo" label-width="90px">
        <el-input
          v-model="queryParams.originalNo"
          placeholder="请输入原始单编号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
<!--      <el-form-item label="创建时间" prop="createTime">-->
<!--        <el-date-picker clearable size="small" style="width: 200px"-->
<!--          v-model="queryParams.createTime"-->
<!--          type="datetime"-->
<!--          value-format="yyyy-MM-dd HH:mm:ss"-->
<!--          placeholder="选择创建时间">-->
<!--        </el-date-picker>-->
<!--      </el-form-item>-->
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="primary"-->
<!--          icon="el-icon-plus"-->
<!--          size="mini"-->
<!--          @click="handleAdd"-->
<!--          v-hasPermi="['erp:accountChangeHistory:add']"-->
<!--        >新增</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="success"-->
<!--          icon="el-icon-edit"-->
<!--          size="mini"-->
<!--          :disabled="single"-->
<!--          @click="handleUpdate"-->
<!--          v-hasPermi="['erp:accountChangeHistory:edit']"-->
<!--        >修改</el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button-->
<!--          type="danger"-->
<!--          icon="el-icon-delete"-->
<!--          size="mini"-->
<!--          :disabled="multiple"-->
<!--          @click="handleDelete"-->
<!--          v-hasPermi="['erp:accountChangeHistory:remove']"-->
<!--        >删除</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:accountChangeHistory:export']"
        >导出</el-button>
      </el-col>
	  <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="accountChangeHistoryList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="ID" align="center" prop="id" v-if="false"/>
      <el-table-column label="账户编号" align="center" prop="accountNo" />
      <el-table-column label="流水编号" width="180" align="center" prop="serialNo" />
      <el-table-column label="账户名称" align="center" prop="accountName" />
<!--      <el-table-column label="类型" align="center" prop="erpAccount.type" :formatter="typeFormat" />-->
      <el-table-column label="子账户类型" align="center" prop="subAccountType" :formatter="subAccountTypeFormat" />
      <el-table-column label="项目" align="center" prop="project" :formatter="projectFormat" width="140"/>
      <el-table-column label="变动前金额" align="center" prop="beforeChangeAmount"  />
      <el-table-column label="存入金额" align="center" prop="depositedAmount" >
        <template slot-scope="scope">
          <span>{{ scope.row.depositedAmount ? '+' + scope.row.depositedAmount : ''}}</span>
        </template>
      </el-table-column>
      <el-table-column label="支出金额" align="center" prop="withdrawalAmount"  />
      <el-table-column label="变动后金额" align="center" prop="afterChangeAmount" />
      <el-table-column label="原始单据类型" align="center" prop="originalOrderType" :formatter="originalOrderTypeFormat" width="100px"/>
      <el-table-column label="原始单编号" align="center" prop="originalNo" width="180" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180"/>
<!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">-->
<!--        <template slot-scope="scope">-->
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-edit"-->
<!--            @click="handleUpdate(scope.row)"-->
<!--            v-hasPermi="['erp:accountChangeHistory:edit']"-->
<!--          >修改</el-button>-->
<!--          <el-button-->
<!--            size="mini"-->
<!--            type="text"-->
<!--            icon="el-icon-delete"-->
<!--            @click="handleDelete(scope.row)"-->
<!--            v-hasPermi="['erp:accountChangeHistory:remove']"-->
<!--          >删除</el-button>-->
<!--        </template>-->
<!--      </el-table-column>-->
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改账户流水对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="账号ID" prop="accountId">
          <el-input v-model="form.accountId" placeholder="请输入账号ID" />
        </el-form-item>
        <el-form-item label="流水编号" prop="serialNo">
          <el-input v-model="form.serialNo" placeholder="请输入流水编号" />
        </el-form-item>
        <el-form-item label="子账户类型" prop="subAccountType">
          <el-select v-model="form.subAccountType" placeholder="请选择子账户类型">
            <el-option
              v-for="dict in subAccountTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="项目" prop="project">
          <el-select v-model="form.project" placeholder="请选择项目">
            <el-option
              v-for="dict in projectOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="变动前金额" prop="beforeChangeAmount">
          <el-input v-model="form.beforeChangeAmount" placeholder="请输入变动前金额" />
        </el-form-item>
        <el-form-item label="存入金额" prop="depositedAmount">
          <el-input v-model="form.depositedAmount" placeholder="请输入存入金额" />
        </el-form-item>
        <el-form-item label="支出金额" prop="withdrawalAmount">
          <el-input v-model="form.withdrawalAmount" placeholder="请输入支出金额" />
        </el-form-item>
        <el-form-item label="变动后金额" prop="afterChangeAmount">
          <el-input v-model="form.afterChangeAmount" placeholder="请输入变动后金额" />
        </el-form-item>
        <el-form-item label="原始单据类型" prop="originalOrderType">
          <el-select v-model="form.originalOrderType" placeholder="请选择原始单据类型">
            <el-option
              v-for="dict in originalOrderTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="原始单编号" prop="originalNo">
          <el-input v-model="form.originalNo" placeholder="请输入原始单编号" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm" v-preventReClick>确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listAccountChangeHistory, getAccountChangeHistory, delAccountChangeHistory, addAccountChangeHistory, updateAccountChangeHistory, exportAccountChangeHistory } from "@/api/erp/accountChangeHistory";
import Template from "../../shop/template/index";

export default {
  name: "AccountChangeHistoryIndex",
  components: {
    Template
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 账户流水表格数据
      accountChangeHistoryList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // ID字典
      idOptions: [],
      typeOptions: [],
      // 账号ID字典
      accountIdOptions: [],
      // 流水编号字典
      serialNoOptions: [],
      // 子账户类型字典
      subAccountTypeOptions: [],
      // 项目字典
      projectOptions: [],
      // 变动前金额字典
      beforeChangeAmountOptions: [],
      // 存入金额字典
      depositedAmountOptions: [],
      // 支出金额字典
      withdrawalAmountOptions: [],
      // 变动后金额字典
      afterChangeAmountOptions: [],
      // 原始单据类型字典
      originalOrderTypeOptions: [],
      // 原始单编号字典
      originalNoOptions: [],
      // 创建时间字典
      createTimeOptions: [],
      // 是否已解冻字典
      unfreezeOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        accountId: null,
        serialNo: null,
        subAccountType: null,
        project: null,
        beforeChangeAmount: null,
        depositedAmount: null,
        withdrawalAmount: null,
        afterChangeAmount: null,
        originalOrderType: null,
        originalNo: null,
        createTime: null,
        name: null,
        type: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      }
    };
  },
  created() {
    this.getList();
    this.getDicts("erp_sub_account_type").then(response => {
      this.subAccountTypeOptions = response.data;
    });
    this.getDicts("erp_project").then(response => {
      this.projectOptions = response.data;
    });
    this.getDicts("erp_original_order_type").then(response => {
      this.originalOrderTypeOptions = response.data;
    });
    this.getDicts("erp_account_type").then(response => {
      this.typeOptions = response.data;
    });
  },
  methods: {
    /** 查询账户流水列表 */
    getList() {
      this.loading = true;
      listAccountChangeHistory(this.queryParams).then(response => {
        this.accountChangeHistoryList = response.rows;
        // console.log("accountChangeHistoryList:" + JSON.stringify(this.accountChangeHistoryList));
        this.total = response.total;
        this.loading = false;
      });
    },
    // ID字典翻译
    idFormat(row, column) {
      return this.selectDictLabel(this.idOptions, row.id);
    },
    // 账号类型字典翻译
    typeFormat(row, column) {
      return this.selectDictLabel(this.typeOptions, row.erpAccount.type);
    },
    // 账号ID字典翻译
    accountIdFormat(row, column) {
      return this.selectDictLabel(this.accountIdOptions, row.accountId);
    },
    // 流水编号字典翻译
    serialNoFormat(row, column) {
      return this.selectDictLabel(this.serialNoOptions, row.serialNo);
    },
    // 子账户类型字典翻译
    subAccountTypeFormat(row, column) {
      return this.selectDictLabel(this.subAccountTypeOptions, row.subAccountType);
    },
    // 项目字典翻译
    projectFormat(row, column) {
      return this.selectDictLabel(this.projectOptions, row.project);
    },
    // 变动前金额字典翻译
    beforeChangeAmountFormat(row, column) {
      return this.selectDictLabel(this.beforeChangeAmountOptions, row.beforeChangeAmount);
    },
    // 存入金额字典翻译
    depositedAmountFormat(row, column) {
      return this.selectDictLabel(this.depositedAmountOptions, row.depositedAmount);
    },
    // 支出金额字典翻译
    withdrawalAmountFormat(row, column) {
      return this.selectDictLabel(this.withdrawalAmountOptions, row.withdrawalAmount);
    },
    // 变动后金额字典翻译
    afterChangeAmountFormat(row, column) {
      return this.selectDictLabel(this.afterChangeAmountOptions, row.afterChangeAmount);
    },
    // 原始单据类型字典翻译
    originalOrderTypeFormat(row, column) {
      return this.selectDictLabel(this.originalOrderTypeOptions, row.originalOrderType);
    },
    // 原始单编号字典翻译
    originalNoFormat(row, column) {
      return this.selectDictLabel(this.originalNoOptions, row.originalNo);
    },
    // 创建时间字典翻译
    createTimeFormat(row, column) {
      return this.selectDictLabel(this.createTimeOptions, row.createTime);
    },
    // 是否已解冻字典翻译
    unfreezeFormat(row, column) {
      return this.selectDictLabel(this.unfreezeOptions, row.unfreeze);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        accountId: null,
        serialNo: null,
        subAccountType: null,
        project: null,
        beforeChangeAmount: null,
        depositedAmount: null,
        withdrawalAmount: null,
        afterChangeAmount: null,
        originalOrderType: null,
        originalNo: null,
        createTime: null,
        unfreeze: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.name = null;
      this.queryParams.type = null;
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加账户流水";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getAccountChangeHistory(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改账户流水";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateAccountChangeHistory(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addAccountChangeHistory(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$confirm('是否确认删除账户流水编号为"' + ids + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delAccountChangeHistory(ids);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有账户流水数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return exportAccountChangeHistory(queryParams);
        }).then(response => {
          this.download(response.msg);
        })
    }
  }
};
</script>
