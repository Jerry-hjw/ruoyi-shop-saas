<template>
  <div class="app-container">
    <!--    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">-->
    <!--      <el-form-item label="单月销售金额【从】" prop="saleAmountFrom">-->
    <!--        <el-input-->
    <!--          v-model="queryParams.saleAmountFrom"-->
    <!--          placeholder="请输入单月销售金额【从】"-->
    <!--          clearable-->
    <!--          size="small"-->
    <!--          @keyup.enter.native="handleQuery"-->
    <!--        />-->
    <!--      </el-form-item>-->
    <!--      <el-form-item label="单月销售金额【到】" prop="saleAmountTo">-->
    <!--        <el-input-->
    <!--          v-model="queryParams.saleAmountTo"-->
    <!--          placeholder="请输入单月销售金额【到】"-->
    <!--          clearable-->
    <!--          size="small"-->
    <!--          @keyup.enter.native="handleQuery"-->
    <!--        />-->
    <!--      </el-form-item>-->
    <!--      <el-form-item label="分润比例【基本】" prop="baseProfitPercent">-->
    <!--        <el-input-->
    <!--          v-model="queryParams.baseProfitPercent"-->
    <!--          placeholder="请输入分润比例【基本】"-->
    <!--          clearable-->
    <!--          size="small"-->
    <!--          @keyup.enter.native="handleQuery"-->
    <!--        />-->
    <!--      </el-form-item>-->
    <!--      <el-form-item label="分润比例【超级】" prop="superProfitPercent">-->
    <!--        <el-input-->
    <!--          v-model="queryParams.superProfitPercent"-->
    <!--          placeholder="请输入分润比例【超级】"-->
    <!--          clearable-->
    <!--          size="small"-->
    <!--          @keyup.enter.native="handleQuery"-->
    <!--        />-->
    <!--      </el-form-item>-->
    <!--      <el-form-item>-->
    <!--        <el-button type="cyan" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>-->
    <!--        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>-->
    <!--      </el-form-item>-->
    <!--    </el-form>-->

    <!--    <el-row :gutter="10" class="mb8">-->
    <!--      <el-col :span="1.5">-->
    <!--        <el-button-->
    <!--          type="primary"-->
    <!--          icon="el-icon-plus"-->
    <!--          size="mini"-->
    <!--          @click="handleAdd"-->
    <!--          v-hasPermi="['shop:rebate:add']"-->
    <!--        >新增-->
    <!--        </el-button>-->
    <!--      </el-col>-->
    <!--      <el-col :span="1.5">-->
    <!--        <el-button-->
    <!--          type="success"-->
    <!--          icon="el-icon-edit"-->
    <!--          size="mini"-->
    <!--          :disabled="single"-->
    <!--          @click="handleUpdate"-->
    <!--          v-hasPermi="['shop:rebate:edit']"-->
    <!--        >修改-->
    <!--        </el-button>-->
    <!--      </el-col>-->
    <!--      <el-col :span="1.5">-->
    <!--        <el-button-->
    <!--          type="danger"-->
    <!--          icon="el-icon-delete"-->
    <!--          size="mini"-->
    <!--          :disabled="multiple"-->
    <!--          @click="handleDelete"-->
    <!--          v-hasPermi="['shop:rebate:remove']"-->
    <!--        >删除-->
    <!--        </el-button>-->
    <!--      </el-col>-->
    <!--      <el-col :span="1.5">-->
    <!--        <el-button-->
    <!--          type="warning"-->
    <!--          icon="el-icon-download"-->
    <!--          size="mini"-->
    <!--          @click="handleExport"-->
    <!--          v-hasPermi="['shop:rebate:export']"-->
    <!--        >导出-->
    <!--        </el-button>-->
    <!--      </el-col>-->
    <!--      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>-->
    <!--    </el-row>-->

    <el-table v-loading="loading" :data="rebateList" @selection-change="handleSelectionChange">
      <!--      <el-table-column type="selection" width="55" align="center"/>-->
      <el-table-column label="分润比例【超级】" align="center" prop="id" v-if="false"/>
      <el-table-column label="单月销售金额" align="center">
        <el-table-column label="从" align="center" prop="saleAmountFrom"/>
        <el-table-column label="到" align="center" prop="saleAmountTo">
          <template slot-scope="scope">
            {{ scope.row.saleAmountTo ? scope.row.saleAmountTo : '以上' }}
          </template>
        </el-table-column>
      </el-table-column>
      <el-table-column label="基本分润比例" align="center" prop="baseProfitPercent">
        <template slot-scope="scope">
          {{ scope.row.baseProfitPercent + '%' }}
        </template>
      </el-table-column>
      <el-table-column label="超额分润比例" align="center" prop="superProfitPercent">
        <template slot-scope="scope">
          {{ scope.row.superProfitPercent + '%' }}
        </template>
      </el-table-column>
      <!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">-->
      <!--        <template slot-scope="scope">-->
      <!--          <el-button-->
      <!--            size="mini"-->
      <!--            type="text"-->
      <!--            icon="el-icon-edit"-->
      <!--            @click="handleUpdate(scope.row)"-->
      <!--            v-hasPermi="['shop:rebate:edit']"-->
      <!--          >修改-->
      <!--          </el-button>-->
      <!--          <el-button-->
      <!--            size="mini"-->
      <!--            type="text"-->
      <!--            icon="el-icon-delete"-->
      <!--            @click="handleDelete(scope.row)"-->
      <!--            v-hasPermi="['shop:rebate:remove']"-->
      <!--          >删除-->
      <!--          </el-button>-->
      <!--        </template>-->
      <!--      </el-table-column>-->
    </el-table>

    <!--    <pagination-->
    <!--      v-show="total>0"-->
    <!--      :total="total"-->
    <!--      :page.sync="queryParams.pageNum"-->
    <!--      :limit.sync="queryParams.pageSize"-->
    <!--      @pagination="getList"-->
    <!--    />-->

    <!-- 添加或修改加盟商返利对话框 -->
    <!--    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>-->
    <!--      <el-form ref="form" :model="form" :rules="rules" label-width="80px">-->
    <!--        <el-form-item label="单月销售金额【从】" prop="saleAmountFrom">-->
    <!--          <el-input v-model="form.saleAmountFrom" placeholder="请输入单月销售金额【从】"/>-->
    <!--        </el-form-item>-->
    <!--        <el-form-item label="单月销售金额【到】" prop="saleAmountTo">-->
    <!--          <el-input v-model="form.saleAmountTo" placeholder="请输入单月销售金额【到】"/>-->
    <!--        </el-form-item>-->
    <!--        <el-form-item label="分润比例【基本】" prop="baseProfitPercent">-->
    <!--          <el-input v-model="form.baseProfitPercent" placeholder="请输入分润比例【基本】"/>-->
    <!--        </el-form-item>-->
    <!--        <el-form-item label="分润比例【超级】" prop="superProfitPercent">-->
    <!--          <el-input v-model="form.superProfitPercent" placeholder="请输入分润比例【超级】"/>-->
    <!--        </el-form-item>-->
    <!--      </el-form>-->
    <!--      <div slot="footer" class="dialog-footer">-->
    <!--        <el-button type="primary" @click="submitForm">确 定</el-button>-->
    <!--        <el-button @click="cancel">取 消</el-button>-->
    <!--      </div>-->
    <!--    </el-dialog>-->
  </div>
</template>

<script>
import { listRebate, getRebate, delRebate, addRebate, updateRebate, exportRebate } from '@/api/shop/allianceRebate'

export default {
  name: 'AllianceRebate',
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
      // 加盟商返利表格数据
      rebateList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        saleAmountFrom: null,
        saleAmountTo: null,
        baseProfitPercent: null,
        superProfitPercent: null
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {}
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询加盟商返利列表 */
    getList() {
      this.loading = true
      listRebate(this.queryParams).then(response => {
        this.rebateList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        saleAmountFrom: null,
        saleAmountTo: null,
        baseProfitPercent: null,
        superProfitPercent: null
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
      this.title = '添加加盟商返利'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getRebate(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改加盟商返利'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateRebate(this.form).then(response => {
              this.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addRebate(this.form).then(response => {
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
      this.$confirm('是否确认删除加盟商返利编号为"' + ids + '"的数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return delRebate(ids)
      }).then(() => {
        this.getList()
        this.msgSuccess('删除成功')
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有加盟商返利数据项?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(function() {
        return exportRebate(queryParams)
      }).then(response => {
        this.download(response.msg)
      })
    }
  }
}
</script>
