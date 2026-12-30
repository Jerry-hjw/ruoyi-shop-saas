<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="auto">
      <el-form-item label="账户名称" prop="accountName">
        <el-input
          v-model="queryParams.accountName"
          placeholder="请输入账号名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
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
      <!--      <el-form-item label="子账户类型" prop="subAccountType" label-width="90px">-->
      <!--        <el-select v-model="queryParams.subAccountType" placeholder="请选择子账户类型" clearable size="small">-->
      <!--          <el-option-->
      <!--            v-for="dict in subAccountTypeOptions"-->
      <!--            :key="dict.dictValue"-->
      <!--            :label="dict.dictLabel"-->
      <!--            :value="dict.dictValue"-->
      <!--          />-->
      <!--        </el-select>-->
      <!--      </el-form-item>-->
      <el-form-item label="项目" prop="project">
        <el-select v-model="queryParams.project" placeholder="请选择项目" clearable size="small">
          <el-option
            v-for="dict in projectOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="原始单据类型" prop="originalOrderType" label-width="100px">
        <el-select v-model="queryParams.originalOrderType" placeholder="请选择原始单据类型" clearable size="small">
          <el-option
            v-for="dict in originalOrderTypeOptions"
            :key="dict.code"
            :label="dict.name"
            :value="dict.code"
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
      <el-form-item>
        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <!--      <el-col :span="1.5">
              <el-button
                type="primary"
                icon="el-icon-plus"
                size="mini"
                @click="handleAdd"
                v-hasPermi="['erp:supplierAccountChangeHistory:add']"
              >新增</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="success"
                icon="el-icon-edit"
                size="mini"
                :disabled="single"
                @click="handleUpdate"
                v-hasPermi="['erp:supplierAccountChangeHistory:edit']"
              >修改</el-button>
            </el-col>
            <el-col :span="1.5">
              <el-button
                type="danger"
                icon="el-icon-delete"
                size="mini"
                :disabled="multiple"
                @click="handleDelete"
                v-hasPermi="['erp:supplierAccountChangeHistory:remove']"
              >删除</el-button>
            </el-col>-->
      <el-col :span="1.5">
        <el-button
          type="warning"
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['erp:supplierAccountChangeHistory:export']"
        >导出
        </el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="historyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="主键id" align="center" prop="id" v-if="false"/>
      <el-table-column label="账户编号" align="center" prop="accountNo"/>
      <el-table-column label="流水编号" width="180" align="center" prop="serialNo"/>
      <el-table-column label="账户名称" align="center" prop="accountName"/>
      <!--      <el-table-column label="子账户类型" align="center" prop="subAccountType" :formatter="subAccountTypeFormat"/>-->
      <el-table-column label="项目" align="center" prop="project">
        <template slot-scope="scope">
          <span>{{ scope.row.project | formatSupplierProject }}</span>
        </template>
      </el-table-column>
      <el-table-column label="变动前金额" align="center" prop="beforeChangeAmount"/>
      <el-table-column label="存入金额" align="center" prop="depositedAmount">
        <template slot-scope="scope">
          <span>{{ scope.row.depositedAmount ? '+' + scope.row.depositedAmount : '' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="支出金额" align="center" prop="withdrawalAmount"/>
      <el-table-column label="变动后金额" align="center" prop="afterChangeAmount"/>
      <el-table-column label="原始单据类型" align="center" prop="originalOrderType">
        <template slot-scope="scope">
          <span>{{ scope.row.originalOrderType | formatSupplierOriginalOrderType }}</span>
        </template>
      </el-table-column>
      <el-table-column label="原始单编号" align="center" prop="originalNo" width="180"/>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180"/>
      <!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
              <template slot-scope="scope">
                <el-button
                  size="mini"
                  type="text"
                  icon="el-icon-edit"
                  @click="handleUpdate(scope.row)"
                  v-hasPermi="['erp:supplierAccountChangeHistory:edit']"
                >修改</el-button>
                <el-button
                  size="mini"
                  type="text"
                  icon="el-icon-delete"
                  @click="handleDelete(scope.row)"
                  v-hasPermi="['erp:supplierAccountChangeHistory:remove']"
                >删除</el-button>
              </template>
            </el-table-column>-->
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改【供应商账户流水】对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="供应商账户id" prop="supplierAccountId">
          <el-input v-model="form.supplierAccountId" placeholder="请输入供应商账户id"/>
        </el-form-item>
        <el-form-item label="流水编号" prop="serialNo">
          <el-input v-model="form.serialNo" placeholder="请输入流水编号"/>
        </el-form-item>
        <el-form-item label="0 => 可用余额" prop="subAccountType">
          <el-select v-model="form.subAccountType" placeholder="请选择0 => 可用余额">
            <el-option
              v-for="dict in subAccountTypeOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="parseInt(dict.dictValue)"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="项目" prop="project">
          <el-input v-model="form.project" placeholder="请输入项目"/>
        </el-form-item>
        <el-form-item label="变动前金额" prop="beforeChangeAmount">
          <el-input v-model="form.beforeChangeAmount" placeholder="请输入变动前金额"/>
        </el-form-item>
        <el-form-item label="存入金额" prop="depositedAmount">
          <el-input v-model="form.depositedAmount" placeholder="请输入存入金额"/>
        </el-form-item>
        <el-form-item label="支出金额" prop="withdrawalAmount">
          <el-input v-model="form.withdrawalAmount" placeholder="请输入支出金额"/>
        </el-form-item>
        <el-form-item label="变动后金额" prop="afterChangeAmount">
          <el-input v-model="form.afterChangeAmount" placeholder="请输入变动后金额"/>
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
          <el-input v-model="form.originalNo" placeholder="请输入原始单编号"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listHistory,
  getHistory,
  delHistory,
  addHistory,
  updateHistory,
  exportHistory
} from '@/api/erp/supplierAccountChangeHistory'
import { SupplierOriginalOrderTypeEnum, SupplierProjectEnum } from '@/enums/erp/SupplierHistoryEnum'

export default {
  name: 'SupplierAccountChangeHistory',
  components: {},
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
      // 【请填写功能名称】表格数据
      historyList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 子账户类型字典
      subAccountTypeOptions: [],
      // 项目字典
      projectOptions: SupplierProjectEnum,
      // 原始单据类型字典
      originalOrderTypeOptions: SupplierOriginalOrderTypeEnum,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        supplierAccountId: null,
        serialNo: null,
        subAccountType: null,
        project: null,
        beforeChangeAmount: null,
        depositedAmount: null,
        withdrawalAmount: null,
        afterChangeAmount: null,
        originalOrderType: null,
        originalNo: null,
        accountName: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {}
    }
  },
  created() {
    this.getList()
    this.getDicts('erp_sub_account_type').then(response => {
      this.subAccountTypeOptions = response.data
    })
    // this.getDicts('erp_project').then(response => {
    //   this.projectOptions = response.data
    // })
    // this.getDicts('erp_original_order_type').then(response => {
    //   this.originalOrderTypeOptions = response.data
    // })
    this.getDicts('erp_account_type').then(response => {
      this.typeOptions = response.data
    })
  },
  filters: {
    formatSupplierProject(code) {
      for (const o of SupplierProjectEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    },
    formatSupplierOriginalOrderType(code) {
      for (const o of SupplierOriginalOrderTypeEnum) {
        if (o.code === code) {
          return o.name
        }
      }
    }
  },
  methods: {
    /** 查询【供应商账户流水】列表 */
    getList() {
      this.loading = true
      listHistory(this.queryParams).then(response => {
        this.historyList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 子账户类型字典翻译
    subAccountTypeFormat(row, column) {
      return this.selectDictLabel(this.subAccountTypeOptions, row.subAccountType)
    },
    // 项目字典翻译
    // projectFormat(row, column) {
    //   return this.selectDictLabel(this.projectOptions, row.project)
    // },
    // 原始单据类型字典翻译
    // originalOrderTypeFormat(row, column) {
    //   return this.selectDictLabel(this.originalOrderTypeOptions, row.originalOrderType)
    // },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        supplierAccountId: null,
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
        accountName: null
      }
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加【供应商账户流水】'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getHistory(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改【供应商账户流水】'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateHistory(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addHistory(this.form).then(response => {
              this.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$confirm('是否确认删除【供应商账户流水】编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delHistory(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有【供应商账户流水】数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportHistory(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    }
  }
}
</script>
